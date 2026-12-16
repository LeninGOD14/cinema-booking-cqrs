package dev.jpap.cinema_booking_cqrs.integration;

import dev.jpap.cinema_booking_cqrs.application.command.CancelTicketPurchaseCommand;
import dev.jpap.cinema_booking_cqrs.application.command.CancelTicketPurchaseCommandHandler;
import dev.jpap.cinema_booking_cqrs.application.command.PurchaseTicketsCommand;
import dev.jpap.cinema_booking_cqrs.application.command.PurchaseTicketsCommandHandler;
import dev.jpap.cinema_booking_cqrs.application.projection.ProjectionDispatcher;
import dev.jpap.cinema_booking_cqrs.application.projection.SynchronizationMode;
import dev.jpap.cinema_booking_cqrs.application.query.CustomerTicketView;
import dev.jpap.cinema_booking_cqrs.application.query.CustomerTicketsQueryPort;
import dev.jpap.cinema_booking_cqrs.application.query.SeatMapQueryPort;
import dev.jpap.cinema_booking_cqrs.application.query.ShowtimesQueryPort;
import dev.jpap.cinema_booking_cqrs.domain.event.TicketPurchaseCancelled;
import dev.jpap.cinema_booking_cqrs.domain.event.TicketsPurchased;
import dev.jpap.cinema_booking_cqrs.domain.purchase.CustomerId;
import dev.jpap.cinema_booking_cqrs.domain.purchase.TicketPurchaseId;
import dev.jpap.cinema_booking_cqrs.domain.screening.ScreeningId;
import dev.jpap.cinema_booking_cqrs.domain.screening.SeatCode;
import dev.jpap.cinema_booking_cqrs.domain.shared.Money;
import dev.jpap.cinema_booking_cqrs.infrastructure.synchronization.ondemand.ReadModelRebuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@AutoConfigureMockMvc
class ReadModelSynchronizationIntegrationTest {

	private static final long CINEMA_COMPLEX_ID = 1;
	private static final long VIP_AUDITORIUM_ID = 3;
	private static final CustomerId CUSTOMER_ID = new CustomerId(4);
	private static final ZoneId TIME_ZONE = ZoneId.of("America/Guayaquil");

	@Autowired
	private MockMvcTester mockMvcTester;
	@Autowired
	private JdbcClient jdbcClient;
	@Autowired
	private StringRedisTemplate stringRedisTemplate;
	@Autowired
	private ProjectionDispatcher projectionDispatcher;
	@Autowired
	private ReadModelRebuilder readModelRebuilder;
	@Autowired
	private PurchaseTicketsCommandHandler purchaseTicketsCommandHandler;
	@Autowired
	private CancelTicketPurchaseCommandHandler cancelTicketPurchaseCommandHandler;
	@Autowired
	private ShowtimesQueryPort showtimesQueryPort;
	@Autowired
	private SeatMapQueryPort seatMapQueryPort;
	@Autowired
	private CustomerTicketsQueryPort customerTicketsQueryPort;

	private Instant startsAt;
	private ScreeningId screeningId;

	@BeforeEach
	void insertScreening() {
		startsAt = Instant.now().plus(Duration.ofDays(40)).truncatedTo(ChronoUnit.MILLIS);
		screeningId = TestScreenings.insertScreening(jdbcClient, 2, VIP_AUDITORIUM_ID, startsAt);
		readModelRebuilder.rebuild();
	}

	@Test
	void shouldLeaveTheSameReadModelWhenEventsAreProjectedTwice() {
		TicketPurchaseId ticketPurchaseId = purchase("A1", "A2");
		List<SeatCode> seats = List.of(SeatCode.parse("A1"), SeatCode.parse("A2"));
		TicketsPurchased purchased = new TicketsPurchased(
				UUID.randomUUID(), findTicket(ticketPurchaseId).purchasedAt(), ticketPurchaseId, screeningId,
				CUSTOMER_ID, seats, Money.usd("24.00"));
		List<Object> viewsAfterPurchase = readViews();

		projectionDispatcher.dispatch(purchased, SynchronizationMode.IMMEDIATE);

		assertThat(readViews()).isEqualTo(viewsAfterPurchase);

		cancelTicketPurchaseCommandHandler.cancelTicketPurchase(new CancelTicketPurchaseCommand(ticketPurchaseId));
		TicketPurchaseCancelled cancelled = new TicketPurchaseCancelled(
				UUID.randomUUID(), Instant.now(), ticketPurchaseId, screeningId, CUSTOMER_ID, seats);
		List<Object> viewsAfterCancellation = readViews();
		assertThat(viewsAfterCancellation).isNotEqualTo(viewsAfterPurchase);
		assertThat(findTicket(ticketPurchaseId).status()).isEqualTo("CANCELLED");

		projectionDispatcher.dispatch(cancelled, SynchronizationMode.IMMEDIATE);

		assertThat(readViews()).isEqualTo(viewsAfterCancellation);
	}

	@Test
	void shouldRestoreTheSameViewsWhenReadModelsAreRebuilt() {
		purchase("B1");
		purchase("B2", "C3");
		List<Object> projectedViews = readViews();
		stringRedisTemplate.opsForSet().remove(
				"cinema:seat-map:%d:taken-seats".formatted(screeningId.value()), "B1");
		stringRedisTemplate.opsForValue().set("cinema:orphan", "outdated");
		assertThat(readViews()).isNotEqualTo(projectedViews);

		assertThat(mockMvcTester.post().uri("/api/administration/read-models/rebuild"))
				.hasStatus(HttpStatus.OK)
				.bodyJson().extractingPath("$.keyCount").asNumber()
				.satisfies(keyCount -> assertThat(keyCount.intValue()).isPositive());

		assertThat(readViews()).isEqualTo(projectedViews);
		assertThat(stringRedisTemplate.hasKey("cinema:orphan")).isFalse();
	}

	private TicketPurchaseId purchase(String... seatCodes) {
		return purchaseTicketsCommandHandler.purchaseTickets(new PurchaseTicketsCommand(
				screeningId, CUSTOMER_ID, Arrays.stream(seatCodes).map(SeatCode::parse).toList()));
	}

	private List<Object> readViews() {
		return List.of(
				showtimesQueryPort.findShowtimes(CINEMA_COMPLEX_ID, LocalDate.ofInstant(startsAt, TIME_ZONE)),
				seatMapQueryPort.findSeatMap(screeningId.value()).orElseThrow(),
				customerTicketsQueryPort.findCustomerTickets(CUSTOMER_ID.value()));
	}

	private CustomerTicketView findTicket(TicketPurchaseId ticketPurchaseId) {
		return customerTicketsQueryPort.findCustomerTickets(CUSTOMER_ID.value()).stream()
				.filter(ticket -> ticket.ticketPurchaseId().equals(ticketPurchaseId.value()))
				.findFirst()
				.orElseThrow();
	}

}

package dev.jpap.cinema_booking_cqrs.integration;

import dev.jpap.cinema_booking_cqrs.application.command.CancelTicketPurchaseCommand;
import dev.jpap.cinema_booking_cqrs.application.command.CancelTicketPurchaseCommandHandler;
import dev.jpap.cinema_booking_cqrs.application.command.PurchaseTicketsCommand;
import dev.jpap.cinema_booking_cqrs.application.command.PurchaseTicketsCommandHandler;
import dev.jpap.cinema_booking_cqrs.application.command.ScheduleScreeningCommand;
import dev.jpap.cinema_booking_cqrs.application.command.ScheduleScreeningCommandHandler;
import dev.jpap.cinema_booking_cqrs.application.projection.ProjectionDispatcher;
import dev.jpap.cinema_booking_cqrs.application.projection.ReadModelRebuilder;
import dev.jpap.cinema_booking_cqrs.application.projection.SynchronizationMode;
import dev.jpap.cinema_booking_cqrs.application.query.CustomerTicketView;
import dev.jpap.cinema_booking_cqrs.application.query.CustomerTicketsQueryPort;
import dev.jpap.cinema_booking_cqrs.application.query.SeatMapQueryPort;
import dev.jpap.cinema_booking_cqrs.application.query.ShowtimesQueryPort;
import dev.jpap.cinema_booking_cqrs.application.query.ShowtimesView;
import dev.jpap.cinema_booking_cqrs.application.query.TopMoviesQueryPort;
import dev.jpap.cinema_booking_cqrs.domain.catalog.AuditoriumId;
import dev.jpap.cinema_booking_cqrs.domain.catalog.CinemaComplexId;
import dev.jpap.cinema_booking_cqrs.domain.catalog.MovieId;
import dev.jpap.cinema_booking_cqrs.domain.event.TicketPurchaseCancelled;
import dev.jpap.cinema_booking_cqrs.domain.event.TicketsPurchased;
import dev.jpap.cinema_booking_cqrs.domain.purchase.CustomerId;
import dev.jpap.cinema_booking_cqrs.domain.purchase.TicketPurchaseId;
import dev.jpap.cinema_booking_cqrs.domain.screening.ScreeningId;
import dev.jpap.cinema_booking_cqrs.domain.screening.SeatCode;
import dev.jpap.cinema_booking_cqrs.domain.shared.Money;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@AutoConfigureMockMvc
class ReadModelSynchronizationIntegrationTest {

	private static final long CINEMA_COMPLEX_ID = 1;
	private static final List<Long> AUDITORIUM_IDS = List.of(1L, 2L, 3L, 4L);
	private static final CustomerId CUSTOMER_ID = new CustomerId(4);
	private static final ZoneId TIME_ZONE = ZoneId.of("America/Guayaquil");

	@Autowired
	private MockMvcTester mockMvcTester;
	@Autowired
	private StringRedisTemplate stringRedisTemplate;
	@Autowired
	private ProjectionDispatcher projectionDispatcher;
	@Autowired
	private ReadModelRebuilder readModelRebuilder;
	@Autowired
	private ScheduleScreeningCommandHandler scheduleScreeningCommandHandler;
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
	@Autowired
	private TopMoviesQueryPort topMoviesQueryPort;

	private Instant startsAt;
	private ScreeningId screeningId;

	@BeforeEach
	void scheduleScreening() {
		startsAt = Instant.now().plus(Duration.ofDays(40)).truncatedTo(ChronoUnit.MILLIS);
		screeningId = scheduleScreeningIn(AUDITORIUM_IDS.getLast());
	}

	@Test
	void shouldLeaveTheSameReadModelWhenEventsAreProjectedTwice() {
		TicketPurchaseId ticketPurchaseId = purchase(screeningId, "A1", "A2");
		TicketsPurchased purchased = new TicketsPurchased(
				UUID.randomUUID(), findTicket(ticketPurchaseId).purchasedAt(), ticketPurchaseId, screeningId, CUSTOMER_ID,
				new MovieId(2), new CinemaComplexId(CINEMA_COMPLEX_ID), startsAt,
				List.of(SeatCode.parse("A1"), SeatCode.parse("A2")), Money.usd("24.00"));
		List<Object> viewsAfterPurchase = readViews();

		projectionDispatcher.dispatch(purchased, SynchronizationMode.IMMEDIATE);

		assertThat(readViews()).isEqualTo(viewsAfterPurchase);

		cancelTicketPurchaseCommandHandler.cancelTicketPurchase(new CancelTicketPurchaseCommand(ticketPurchaseId));
		TicketPurchaseCancelled cancelled = new TicketPurchaseCancelled(
				UUID.randomUUID(), Instant.now(), ticketPurchaseId, screeningId, CUSTOMER_ID,
				new MovieId(2), new CinemaComplexId(CINEMA_COMPLEX_ID), startsAt,
				purchased.occurredAt(), purchased.seats());
		List<Object> viewsAfterCancellation = readViews();
		assertThat(viewsAfterCancellation).isNotEqualTo(viewsAfterPurchase);
		assertThat(findTicket(ticketPurchaseId).status()).isEqualTo("CANCELLED");

		projectionDispatcher.dispatch(cancelled, SynchronizationMode.IMMEDIATE);

		assertThat(readViews()).isEqualTo(viewsAfterCancellation);
	}

	@Test
	void shouldRestoreTheSameViewsWhenReadModelsAreRebuilt() {
		purchase(screeningId, "B1");
		purchase(screeningId, "B2", "C3");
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

	@Test
	void shouldDetectOutdatedReadModelWhenLatestScreeningIsMissing() {
		readModelRebuilder.rebuild();
		assertThat(readModelRebuilder.isReadModelOutdated()).isFalse();

		stringRedisTemplate.delete("cinema:seat-map:%d:layout".formatted(screeningId.value()));

		assertThat(readModelRebuilder.isReadModelOutdated()).isTrue();
		readModelRebuilder.rebuild();
	}

	@Test
	void shouldKeepEveryAvailabilityWhenScreeningsOfTheSameDaySellConcurrently() throws Exception {
		startsAt = startsAt.plusMillis(1);
		List<ScreeningId> screeningIds = AUDITORIUM_IDS.stream().map(this::scheduleScreeningIn).toList();
		CountDownLatch startSignal = new CountDownLatch(1);
		try (ExecutorService executorService = Executors.newFixedThreadPool(screeningIds.size())) {
			List<Future<?>> pendingSales = new ArrayList<>();
			for (ScreeningId concurrentScreeningId : screeningIds) {
				pendingSales.add(executorService.submit(() -> {
					startSignal.await();
					for (int seatNumber = 1; seatNumber <= 8; seatNumber++) {
						purchase(concurrentScreeningId, "A" + seatNumber);
					}
					return null;
				}));
			}
			startSignal.countDown();
			for (Future<?> pendingSale : pendingSales) {
				pendingSale.get();
			}
		}

		assertThat(readShowtimes().movies().stream().flatMap(movie -> movie.screenings().stream()))
				.filteredOn(showtime -> screeningIds.contains(new ScreeningId(showtime.screeningId())))
				.hasSize(screeningIds.size())
				.allSatisfy(showtime ->
						assertThat(showtime.availableSeats()).isEqualTo(showtime.totalSeats() - 8));
	}

	private ScreeningId scheduleScreeningIn(long auditoriumId) {
		return scheduleScreeningCommandHandler.scheduleScreening(new ScheduleScreeningCommand(
				new MovieId(2), new AuditoriumId(auditoriumId), startsAt));
	}

	private TicketPurchaseId purchase(ScreeningId purchasedScreeningId, String... seatCodes) {
		return purchaseTicketsCommandHandler.purchaseTickets(new PurchaseTicketsCommand(
				purchasedScreeningId, CUSTOMER_ID, Arrays.stream(seatCodes).map(SeatCode::parse).toList()));
	}

	private List<Object> readViews() {
		return List.of(
				readShowtimes(),
				seatMapQueryPort.findSeatMap(screeningId.value()).orElseThrow(),
				customerTicketsQueryPort.findCustomerTickets(CUSTOMER_ID.value()),
				topMoviesQueryPort.findTopMovies(LocalDate.now(TIME_ZONE)));
	}

	private ShowtimesView readShowtimes() {
		return showtimesQueryPort.findShowtimes(CINEMA_COMPLEX_ID, LocalDate.ofInstant(startsAt, TIME_ZONE));
	}

	private CustomerTicketView findTicket(TicketPurchaseId ticketPurchaseId) {
		return customerTicketsQueryPort.findCustomerTickets(CUSTOMER_ID.value()).stream()
				.filter(ticket -> ticket.ticketPurchaseId().equals(ticketPurchaseId.value()))
				.findFirst()
				.orElseThrow();
	}

}

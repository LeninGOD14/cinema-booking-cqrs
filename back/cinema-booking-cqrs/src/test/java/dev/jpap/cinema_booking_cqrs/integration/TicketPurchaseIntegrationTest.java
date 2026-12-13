package dev.jpap.cinema_booking_cqrs.integration;

import dev.jpap.cinema_booking_cqrs.application.command.CancelTicketPurchaseCommand;
import dev.jpap.cinema_booking_cqrs.application.command.CancelTicketPurchaseCommandHandler;
import dev.jpap.cinema_booking_cqrs.application.command.PurchaseTicketsCommand;
import dev.jpap.cinema_booking_cqrs.application.command.PurchaseTicketsCommandHandler;
import dev.jpap.cinema_booking_cqrs.application.command.ScheduleScreeningCommand;
import dev.jpap.cinema_booking_cqrs.application.command.ScheduleScreeningCommandHandler;
import dev.jpap.cinema_booking_cqrs.application.query.CustomerTicketsQueryPort;
import dev.jpap.cinema_booking_cqrs.application.query.SeatMapQueryPort;
import dev.jpap.cinema_booking_cqrs.application.query.ShowtimesQueryPort;
import dev.jpap.cinema_booking_cqrs.domain.catalog.AuditoriumId;
import dev.jpap.cinema_booking_cqrs.domain.catalog.MovieId;
import dev.jpap.cinema_booking_cqrs.domain.exception.ConflictingStateException;
import dev.jpap.cinema_booking_cqrs.domain.exception.SeatAlreadyTakenException;
import dev.jpap.cinema_booking_cqrs.domain.purchase.CustomerId;
import dev.jpap.cinema_booking_cqrs.domain.purchase.TicketPurchaseId;
import dev.jpap.cinema_booking_cqrs.domain.screening.ScreeningId;
import dev.jpap.cinema_booking_cqrs.domain.screening.SeatCode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@AutoConfigureMockMvc
class TicketPurchaseIntegrationTest {

	private static final long MOVIE_ID = 2;
	private static final long VIP_AUDITORIUM_ID = 4;
	private static final long CINEMA_COMPLEX_ID = 1;
	private static final long CUSTOMER_ID = 3;

	@Autowired
	private MockMvcTester mockMvcTester;
	@Autowired
	private ScheduleScreeningCommandHandler scheduleScreeningCommandHandler;
	@Autowired
	private PurchaseTicketsCommandHandler purchaseTicketsCommandHandler;
	@Autowired
	private CancelTicketPurchaseCommandHandler cancelTicketPurchaseCommandHandler;
	@Autowired
	private SeatMapQueryPort seatMapQueryPort;
	@Autowired
	private CustomerTicketsQueryPort customerTicketsQueryPort;
	@Autowired
	private ShowtimesQueryPort showtimesQueryPort;

	private Instant startsAt;
	private ScreeningId screeningId;

	@BeforeEach
	void scheduleScreening() {
		startsAt = Instant.now().plus(Duration.ofDays(30)).truncatedTo(ChronoUnit.MILLIS);
		screeningId = scheduleScreeningCommandHandler.scheduleScreening(new ScheduleScreeningCommand(
				new MovieId(MOVIE_ID), new AuditoriumId(VIP_AUDITORIUM_ID), startsAt));
	}

	@Test
	void shouldReflectPurchaseInEveryView() {
		assertThat(postPurchase("[\"B10\"]")).hasStatus(HttpStatus.UNPROCESSABLE_CONTENT);
		assertThat(postPurchase("[\"B2\",\"B1\"]")).hasStatus(HttpStatus.CREATED)
				.bodyJson().extractingPath("$.ticketPurchaseId").isNotNull();

		assertThat(takenSeats()).containsExactly("B1", "B2");
		assertThat(findAvailableSeats()).isEqualTo(30);
		assertThat(customerTicketsQueryPort.findCustomerTickets(CUSTOMER_ID))
				.filteredOn(ticket -> ticket.startsAt().equals(startsAt))
				.singleElement()
				.satisfies(ticket -> {
					assertThat(ticket.status()).isEqualTo("CONFIRMED");
					assertThat(ticket.seatCodes()).containsExactly("B1", "B2");
					assertThat(ticket.total()).isEqualByComparingTo("24.00");
				});
	}

	@Test
	void shouldRespondConflictWithViolatedRuleWhenSeatIsAlreadyTaken() {
		postPurchase("[\"A1\"]");

		assertThat(postPurchase("[\"A1\"]")).hasStatus(HttpStatus.CONFLICT)
				.bodyJson().extractingPath("$.rule").isEqualTo("SeatAlreadyTaken");
	}

	@Test
	void shouldReleaseSeatsWhenPurchaseIsCancelled() {
		TicketPurchaseId ticketPurchaseId = purchaseSeat("C3");

		assertThat(mockMvcTester.delete().uri("/api/ticket-purchases/{id}", ticketPurchaseId.value()))
				.hasStatus(HttpStatus.NO_CONTENT);

		assertThat(takenSeats()).isEmpty();
		assertThat(purchaseSeat("C3")).isNotNull();
	}

	@Test
	void shouldRespondNotFoundForUnknownScreening() {
		assertThat(mockMvcTester.get().uri("/api/screenings/1/seat-map")).hasStatus(HttpStatus.NOT_FOUND);
	}

	@Test
	void shouldRejectSecondScreeningInSameAuditoriumAtSameTime() {
		assertThat(mockMvcTester.post().uri("/api/screenings")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"movieId\":%d,\"auditoriumId\":%d,\"startsAt\":\"%s\"}"
						.formatted(MOVIE_ID, VIP_AUDITORIUM_ID, startsAt)))
				.hasStatus(HttpStatus.CONFLICT)
				.bodyJson().extractingPath("$.rule").isEqualTo("AuditoriumAlreadyBooked");
	}

	@Test
	void shouldConfirmOnlyOneOfManyConcurrentPurchasesOfTheSameSeat() throws Exception {
		List<Boolean> confirmations = runConcurrently(12, () -> {
			try {
				purchaseSeat("D4");
				return true;
			} catch (SeatAlreadyTakenException exception) {
				return false;
			}
		});

		assertThat(confirmations).filteredOn(confirmed -> confirmed).hasSize(1);
		assertThat(takenSeats()).containsExactly("D4");
	}

	@Test
	void shouldCancelOnlyOnceWhenCancelledConcurrently() throws Exception {
		TicketPurchaseId ticketPurchaseId = purchaseSeat("D5");

		List<Boolean> cancellations = runConcurrently(6, () -> {
			try {
				cancelTicketPurchaseCommandHandler.cancelTicketPurchase(
						new CancelTicketPurchaseCommand(ticketPurchaseId));
				return true;
			} catch (ConflictingStateException exception) {
				return false;
			}
		});

		assertThat(cancellations).filteredOn(cancelled -> cancelled).hasSize(1);
		assertThat(takenSeats()).isEmpty();
	}

	private List<Boolean> runConcurrently(int attemptCount, Callable<Boolean> attempt) throws Exception {
		CountDownLatch startSignal = new CountDownLatch(1);
		try (ExecutorService executorService = Executors.newFixedThreadPool(attemptCount)) {
			List<Future<Boolean>> pendingAttempts = IntStream.range(0, attemptCount)
					.mapToObj(attemptNumber -> executorService.submit(() -> {
						startSignal.await();
						return attempt.call();
					}))
					.toList();
			startSignal.countDown();
			List<Boolean> outcomes = new ArrayList<>();
			for (Future<Boolean> pendingAttempt : pendingAttempts) {
				outcomes.add(pendingAttempt.get());
			}
			return outcomes;
		}
	}

	private TicketPurchaseId purchaseSeat(String seatCode) {
		return purchaseTicketsCommandHandler.purchaseTickets(new PurchaseTicketsCommand(
				screeningId, new CustomerId(CUSTOMER_ID), List.of(SeatCode.parse(seatCode))));
	}

	private MvcTestResult postPurchase(String seatCodesJson) {
		return mockMvcTester.post().uri("/api/ticket-purchases")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"screeningId\":%d,\"customerId\":%d,\"seatCodes\":%s}"
						.formatted(screeningId.value(), CUSTOMER_ID, seatCodesJson))
				.exchange();
	}

	private List<String> takenSeats() {
		return seatMapQueryPort.findSeatMap(screeningId.value()).orElseThrow().takenSeats();
	}

	private int findAvailableSeats() {
		LocalDate screeningDate = LocalDate.ofInstant(startsAt, ZoneId.of("America/Guayaquil"));
		return showtimesQueryPort.findShowtimes(CINEMA_COMPLEX_ID, screeningDate).movies().stream()
				.flatMap(movie -> movie.screenings().stream())
				.filter(screening -> screening.screeningId() == screeningId.value())
				.findFirst()
				.orElseThrow()
				.availableSeats();
	}

}

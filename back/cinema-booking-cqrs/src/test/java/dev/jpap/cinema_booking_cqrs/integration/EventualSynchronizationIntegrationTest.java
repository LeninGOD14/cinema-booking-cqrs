package dev.jpap.cinema_booking_cqrs.integration;

import dev.jpap.cinema_booking_cqrs.application.command.CancelTicketPurchaseCommand;
import dev.jpap.cinema_booking_cqrs.application.command.CancelTicketPurchaseCommandHandler;
import dev.jpap.cinema_booking_cqrs.application.command.PurchaseTicketsCommand;
import dev.jpap.cinema_booking_cqrs.application.command.PurchaseTicketsCommandHandler;
import dev.jpap.cinema_booking_cqrs.application.command.RateMovieCommand;
import dev.jpap.cinema_booking_cqrs.application.command.RateMovieCommandHandler;
import dev.jpap.cinema_booking_cqrs.application.query.CustomerTicketView;
import dev.jpap.cinema_booking_cqrs.application.query.CustomerTicketsQueryPort;
import dev.jpap.cinema_booking_cqrs.application.query.MovieRatingQueryPort;
import dev.jpap.cinema_booking_cqrs.application.query.SeatMapQueryPort;
import dev.jpap.cinema_booking_cqrs.domain.purchase.CustomerId;
import dev.jpap.cinema_booking_cqrs.domain.purchase.TicketPurchaseId;
import dev.jpap.cinema_booking_cqrs.domain.rating.StarRating;
import dev.jpap.cinema_booking_cqrs.domain.screening.ScreeningId;
import dev.jpap.cinema_booking_cqrs.domain.screening.SeatCode;
import dev.jpap.cinema_booking_cqrs.infrastructure.synchronization.ondemand.ReadModelRebuilder;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

@SpringBootTest(properties = {
		"cinema.synchronization.mode=EVENTUAL",
		"cinema.synchronization.eventual.artificial-delay=700ms"
})
@AutoConfigureMockMvc
class EventualSynchronizationIntegrationTest {

	private static final long VIP_AUDITORIUM_ID = 6;
	private static final CustomerId CUSTOMER_ID = new CustomerId(5);
	private static final Duration PROJECTION_TIMEOUT = Duration.ofSeconds(30);

	@Autowired
	private MockMvcTester mockMvcTester;
	@Autowired
	private JdbcClient jdbcClient;
	@Autowired
	private ReadModelRebuilder readModelRebuilder;
	@Autowired
	private PurchaseTicketsCommandHandler purchaseTicketsCommandHandler;
	@Autowired
	private CancelTicketPurchaseCommandHandler cancelTicketPurchaseCommandHandler;
	@Autowired
	private RateMovieCommandHandler rateMovieCommandHandler;
	@Autowired
	private MovieRatingQueryPort movieRatingQueryPort;
	@Autowired
	private SeatMapQueryPort seatMapQueryPort;
	@Autowired
	private CustomerTicketsQueryPort customerTicketsQueryPort;

	@Test
	void shouldProjectPurchaseAndCancellationAfterTheCommandHasFinished() {
		ScreeningId screeningId = TestScreenings.insertScreening(
				jdbcClient, 3, VIP_AUDITORIUM_ID, Instant.now().plus(Duration.ofDays(50)));
		readModelRebuilder.rebuild();

		TicketPurchaseId ticketPurchaseId = purchaseTicketsCommandHandler.purchaseTickets(new PurchaseTicketsCommand(
				screeningId, CUSTOMER_ID, List.of(SeatCode.parse("A1"), SeatCode.parse("A2"))));

		assertThat(takenSeats(screeningId)).isEmpty();
		assertThat(mockMvcTester.get().uri(
				"/api/administration/diagnostics/screenings/{id}/consistency", screeningId.value()))
				.bodyJson().extractingPath("$.missingInRedis").asArray().containsExactlyInAnyOrder("A1", "A2");
		await().atMost(PROJECTION_TIMEOUT).until(() -> statusesOf(ticketPurchaseId).contains("CONFIRMED"));
		assertThat(takenSeats(screeningId)).containsExactly("A1", "A2");

		cancelTicketPurchaseCommandHandler.cancelTicketPurchase(new CancelTicketPurchaseCommand(ticketPurchaseId));

		assertThat(statusesOf(ticketPurchaseId)).containsExactly("CONFIRMED");
		await().atMost(PROJECTION_TIMEOUT).until(() -> statusesOf(ticketPurchaseId).contains("CANCELLED"));
		assertThat(takenSeats(screeningId)).isEmpty();
	}

	@Test
	void shouldProjectMovieRatingAfterTheCommandHasFinished() {
		long movieId = 3;
		jdbcClient.sql("delete from movie_rating where movie_id = :movieId").param("movieId", movieId).update();
		ScreeningId screeningId = TestScreenings.insertScreening(
				jdbcClient, movieId, VIP_AUDITORIUM_ID, Instant.now().plus(Duration.ofDays(55)));
		readModelRebuilder.rebuild();
		purchaseTicketsCommandHandler.purchaseTickets(
				new PurchaseTicketsCommand(screeningId, CUSTOMER_ID, List.of(SeatCode.parse("B1"))));
		TestScreenings.startScreening(jdbcClient, screeningId);

		rateMovieCommandHandler.rateMovie(new RateMovieCommand(screeningId, CUSTOMER_ID, new StarRating(4)));

		assertThat(countRatings(movieId)).isZero();
		assertThat(mockMvcTester.get().uri(
				"/api/administration/diagnostics/movies/{id}/rating-consistency", movieId))
				.bodyJson().extractingPath("$.consistent").isEqualTo(false);

		await().atMost(PROJECTION_TIMEOUT).until(() -> countRatings(movieId) == 1);
		assertThat(movieRatingQueryPort.findMovieRating(movieId).orElseThrow().averageStars())
				.isEqualByComparingTo("4.00");
	}

	private int countRatings(long movieId) {
		return movieRatingQueryPort.findMovieRating(movieId).orElseThrow().ratingCount();
	}

	private List<String> takenSeats(ScreeningId screeningId) {
		return seatMapQueryPort.findSeatMap(screeningId.value()).orElseThrow().takenSeats();
	}

	private List<String> statusesOf(TicketPurchaseId ticketPurchaseId) {
		return customerTicketsQueryPort.findCustomerTickets(CUSTOMER_ID.value()).stream()
				.filter(ticket -> ticket.ticketPurchaseId().equals(ticketPurchaseId.value()))
				.map(CustomerTicketView::status)
				.toList();
	}

}

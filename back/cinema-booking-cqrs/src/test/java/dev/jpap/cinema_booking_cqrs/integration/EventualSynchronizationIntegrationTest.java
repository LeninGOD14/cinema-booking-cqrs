package dev.jpap.cinema_booking_cqrs.integration;

import dev.jpap.cinema_booking_cqrs.application.command.CancelTicketPurchaseCommand;
import dev.jpap.cinema_booking_cqrs.application.command.CancelTicketPurchaseCommandHandler;
import dev.jpap.cinema_booking_cqrs.application.command.PurchaseTicketsCommand;
import dev.jpap.cinema_booking_cqrs.application.command.PurchaseTicketsCommandHandler;
import dev.jpap.cinema_booking_cqrs.application.command.ScheduleScreeningCommand;
import dev.jpap.cinema_booking_cqrs.application.command.ScheduleScreeningCommandHandler;
import dev.jpap.cinema_booking_cqrs.application.query.CustomerTicketView;
import dev.jpap.cinema_booking_cqrs.application.query.CustomerTicketsQueryPort;
import dev.jpap.cinema_booking_cqrs.application.query.SeatMapQueryPort;
import dev.jpap.cinema_booking_cqrs.application.query.SynchronizationLagsQueryPort;
import dev.jpap.cinema_booking_cqrs.domain.catalog.AuditoriumId;
import dev.jpap.cinema_booking_cqrs.domain.catalog.MovieId;
import dev.jpap.cinema_booking_cqrs.domain.purchase.CustomerId;
import dev.jpap.cinema_booking_cqrs.domain.purchase.TicketPurchaseId;
import dev.jpap.cinema_booking_cqrs.domain.screening.ScreeningId;
import dev.jpap.cinema_booking_cqrs.domain.screening.SeatCode;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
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

	private static final CustomerId CUSTOMER_ID = new CustomerId(5);
	private static final Duration PROJECTION_TIMEOUT = Duration.ofSeconds(30);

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
	private SynchronizationLagsQueryPort synchronizationLagsQueryPort;

	@Test
	void shouldProjectPurchaseAndCancellationAfterTheCommandHasFinished() {
		ScreeningId screeningId = scheduleScreeningCommandHandler.scheduleScreening(new ScheduleScreeningCommand(
				new MovieId(3), new AuditoriumId(14), Instant.now().plus(Duration.ofDays(50))));
		await().atMost(PROJECTION_TIMEOUT).until(() -> seatMapQueryPort.findSeatMap(screeningId.value()).isPresent());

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
		await().atMost(PROJECTION_TIMEOUT).untilAsserted(() ->
				assertThat(synchronizationLagsQueryPort.findRecentLags())
						.filteredOn(lag -> lag.aggregateId().equals(ticketPurchaseId.value().toString()))
						.hasSize(2)
						.allSatisfy(lag -> {
							assertThat(lag.synchronizationMode()).isEqualTo("EVENTUAL");
							assertThat(lag.lagMilliseconds()).isGreaterThanOrEqualTo(700);
						}));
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

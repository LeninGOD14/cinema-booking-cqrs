package dev.jpap.cinema_booking_cqrs.domain.purchase;

import dev.jpap.cinema_booking_cqrs.domain.event.TicketPurchaseCancelled;
import dev.jpap.cinema_booking_cqrs.domain.event.TicketsPurchased;
import dev.jpap.cinema_booking_cqrs.domain.exception.CancellationDeadlineExceededException;
import dev.jpap.cinema_booking_cqrs.domain.exception.TicketPurchaseAlreadyCancelledException;
import dev.jpap.cinema_booking_cqrs.domain.screening.Screening;
import dev.jpap.cinema_booking_cqrs.domain.screening.SeatCode;
import dev.jpap.cinema_booking_cqrs.domain.shared.Money;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;

import static dev.jpap.cinema_booking_cqrs.domain.DomainFixtures.CURRENT_TIME;
import static dev.jpap.cinema_booking_cqrs.domain.DomainFixtures.CUSTOMER_ID;
import static dev.jpap.cinema_booking_cqrs.domain.DomainFixtures.SCREENING_START;
import static dev.jpap.cinema_booking_cqrs.domain.DomainFixtures.scheduledScreening;
import static dev.jpap.cinema_booking_cqrs.domain.DomainFixtures.seats;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

class TicketPurchaseTest {

	private static final Instant CANCELLATION_DEADLINE = SCREENING_START.minus(Duration.ofHours(2));

	private final Screening screening = scheduledScreening();

	@Test
	void shouldConfirmPurchaseAndRegisterTicketsPurchasedEvent() {
		TicketPurchase ticketPurchase = purchaseSeats("B2", "B1");

		assertThat(ticketPurchase.status()).isEqualTo(TicketPurchaseStatus.CONFIRMED);
		assertThat(ticketPurchase.total()).isEqualTo(Money.usd("24.00"));
		assertThat(ticketPurchase.releaseRegisteredEvents()).singleElement()
				.isInstanceOfSatisfying(TicketsPurchased.class, event -> {
					assertThat(event.ticketPurchaseId()).isEqualTo(ticketPurchase.id());
					assertThat(event.screeningId()).isEqualTo(screening.id());
					assertThat(event.customerId()).isEqualTo(CUSTOMER_ID);
					assertThat(event.seats()).containsExactly(SeatCode.parse("B1"), SeatCode.parse("B2"));
					assertThat(event.total()).isEqualTo(Money.usd("24.00"));
				});
	}

	@Test
	void shouldReleaseSeatsAndRegisterEventWhenCancelledAtTheDeadline() {
		TicketPurchase ticketPurchase = purchaseSeats("B1");
		ticketPurchase.releaseRegisteredEvents();

		ticketPurchase.cancel(screening, CANCELLATION_DEADLINE);

		assertThat(ticketPurchase.status()).isEqualTo(TicketPurchaseStatus.CANCELLED);
		assertThat(screening.takenSeats()).isEmpty();
		assertThat(ticketPurchase.releaseRegisteredEvents()).singleElement()
				.isInstanceOfSatisfying(TicketPurchaseCancelled.class,
						event -> assertThat(event.releasedSeats()).containsExactly(SeatCode.parse("B1")));
	}

	@Test
	void shouldRejectCancellationAfterTheDeadline() {
		TicketPurchase ticketPurchase = purchaseSeats("B1");

		assertThatExceptionOfType(CancellationDeadlineExceededException.class)
				.isThrownBy(() -> ticketPurchase.cancel(screening, CANCELLATION_DEADLINE.plusSeconds(1)));
		assertThat(ticketPurchase.status()).isEqualTo(TicketPurchaseStatus.CONFIRMED);
		assertThat(screening.takenSeats()).hasSize(1);
	}

	@Test
	void shouldRejectCancellingTwiceWithoutReleasingSeatsSoldAgain() {
		TicketPurchase ticketPurchase = purchaseSeats("B1");
		ticketPurchase.cancel(screening, CURRENT_TIME);
		purchaseSeats("B1");

		assertThatExceptionOfType(TicketPurchaseAlreadyCancelledException.class)
				.isThrownBy(() -> ticketPurchase.cancel(screening, CURRENT_TIME));
		assertThat(screening.takenSeats()).hasSize(1);
	}

	private TicketPurchase purchaseSeats(String... seatCodes) {
		return TicketPurchase.purchaseSeats(
				TicketPurchaseId.generate(), CUSTOMER_ID, screening, seats(seatCodes), CURRENT_TIME);
	}

}

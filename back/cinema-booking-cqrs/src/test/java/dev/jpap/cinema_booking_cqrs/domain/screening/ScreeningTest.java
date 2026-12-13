package dev.jpap.cinema_booking_cqrs.domain.screening;

import dev.jpap.cinema_booking_cqrs.domain.catalog.MovieId;
import dev.jpap.cinema_booking_cqrs.domain.event.ScreeningScheduled;
import dev.jpap.cinema_booking_cqrs.domain.exception.InvalidSeatCodeException;
import dev.jpap.cinema_booking_cqrs.domain.exception.InvalidSeatQuantityException;
import dev.jpap.cinema_booking_cqrs.domain.exception.ScreeningAlreadyStartedException;
import dev.jpap.cinema_booking_cqrs.domain.exception.ScreeningNotInFutureException;
import dev.jpap.cinema_booking_cqrs.domain.exception.SeatAlreadyTakenException;
import dev.jpap.cinema_booking_cqrs.domain.exception.SeatNotInAuditoriumException;
import dev.jpap.cinema_booking_cqrs.domain.shared.Money;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.HashSet;
import java.util.Set;

import static dev.jpap.cinema_booking_cqrs.domain.DomainFixtures.CURRENT_TIME;
import static dev.jpap.cinema_booking_cqrs.domain.DomainFixtures.SCREENING_START;
import static dev.jpap.cinema_booking_cqrs.domain.DomainFixtures.scheduledScreening;
import static dev.jpap.cinema_booking_cqrs.domain.DomainFixtures.seats;
import static dev.jpap.cinema_booking_cqrs.domain.DomainFixtures.vipAuditorium;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

class ScreeningTest {

	@Test
	void shouldRegisterScreeningScheduledEventWhenScheduled() {
		Screening screening = scheduledScreening();

		assertThat(screening.releaseRegisteredEvents()).singleElement()
				.isInstanceOfSatisfying(ScreeningScheduled.class, event -> {
					assertThat(event.aggregateId()).isEqualTo("1000");
					assertThat(event.occurredAt()).isEqualTo(CURRENT_TIME);
					assertThat(event.startsAt()).isEqualTo(SCREENING_START);
					assertThat(event.seatPrice()).isEqualTo(Money.usd("12.00"));
				});
		assertThat(screening.releaseRegisteredEvents()).isEmpty();
	}

	@Test
	void shouldRejectSchedulingInThePast() {
		assertThatExceptionOfType(ScreeningNotInFutureException.class).isThrownBy(() -> Screening.schedule(
				new ScreeningId(1000), new MovieId(2), vipAuditorium(), CURRENT_TIME, CURRENT_TIME));
	}

	@Test
	void shouldMarkSeatsAsTakenAndReturnTotalWhenSeatsAreSold() {
		Screening screening = scheduledScreening();

		Money total = screening.sellSeats(seats("A1", "A2"), CURRENT_TIME);

		assertThat(total).isEqualTo(Money.usd("24.00"));
		assertThat(screening.takenSeats()).containsExactlyInAnyOrderElementsOf(seats("A1", "A2"));
	}

	@Test
	void shouldRejectPurchaseWhenSeatIsAlreadyTaken() {
		Screening screening = scheduledScreening();
		screening.sellSeats(seats("A1"), CURRENT_TIME);

		assertThatExceptionOfType(SeatAlreadyTakenException.class)
				.isThrownBy(() -> screening.sellSeats(seats("A1", "A2"), CURRENT_TIME))
				.withMessageContaining("[A1]");
		assertThat(screening.takenSeats()).containsExactlyElementsOf(seats("A1"));
	}

	@ParameterizedTest
	@ValueSource(strings = {"E1", "A9", "Z1"})
	void shouldRejectPurchaseWhenSeatIsNotInAuditorium(String seatCode) {
		assertThatExceptionOfType(SeatNotInAuditoriumException.class)
				.isThrownBy(() -> scheduledScreening().sellSeats(seats(seatCode), CURRENT_TIME));
	}

	@Test
	void shouldRejectPurchaseWhenScreeningAlreadyStarted() {
		assertThatExceptionOfType(ScreeningAlreadyStartedException.class)
				.isThrownBy(() -> scheduledScreening().sellSeats(seats("A1"), SCREENING_START));
	}

	@Test
	void shouldRejectPurchaseWithoutSeats() {
		assertThatExceptionOfType(InvalidSeatQuantityException.class)
				.isThrownBy(() -> scheduledScreening().sellSeats(Set.of(), CURRENT_TIME));
	}

	@Test
	void shouldAcceptTenSeatsAndRejectElevenSeats() {
		Set<SeatCode> tenSeats = seats("A1", "A2", "A3", "A4", "A5", "A6", "A7", "A8", "B1", "B2");
		Set<SeatCode> elevenSeats = new HashSet<>(tenSeats);
		elevenSeats.add(SeatCode.parse("B3"));

		assertThatExceptionOfType(InvalidSeatQuantityException.class)
				.isThrownBy(() -> scheduledScreening().sellSeats(elevenSeats, CURRENT_TIME));
		assertThat(scheduledScreening().sellSeats(tenSeats, CURRENT_TIME)).isEqualTo(Money.usd("120.00"));
	}

	@ParameterizedTest
	@ValueSource(strings = {"", "A", "A0", "7F", "a1", "A100"})
	void shouldRejectMalformedSeatCode(String seatCode) {
		assertThatExceptionOfType(InvalidSeatCodeException.class).isThrownBy(() -> SeatCode.parse(seatCode));
	}

}

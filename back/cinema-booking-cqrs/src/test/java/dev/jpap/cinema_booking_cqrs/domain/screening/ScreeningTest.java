package dev.jpap.cinema_booking_cqrs.domain.screening;

import dev.jpap.cinema_booking_cqrs.domain.exception.InvalidSeatQuantityException;
import dev.jpap.cinema_booking_cqrs.domain.exception.ScreeningAlreadyStartedException;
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
import static dev.jpap.cinema_booking_cqrs.domain.DomainFixtures.seats;
import static dev.jpap.cinema_booking_cqrs.domain.DomainFixtures.vipScreening;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class ScreeningTest {

	@Test
	void shouldMarkSeatsAsTakenAndReturnTotalWhenSeatsAreSold() {
		Screening screening = vipScreening();

		Money total = screening.sellSeats(seats("A1", "A2"), CURRENT_TIME);

		assertThat(total).isEqualTo(Money.usd("24.00"));
		assertThat(screening.takenSeats()).containsExactlyInAnyOrderElementsOf(seats("A1", "A2"));
	}

	@Test
	void shouldRejectPurchaseWhenSeatIsAlreadyTaken() {
		Screening screening = vipScreening();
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
				.isThrownBy(() -> vipScreening().sellSeats(seats(seatCode), CURRENT_TIME));
	}

	@Test
	void shouldRejectPurchaseWhenScreeningAlreadyStarted() {
		assertThatExceptionOfType(ScreeningAlreadyStartedException.class)
				.isThrownBy(() -> vipScreening().sellSeats(seats("A1"), SCREENING_START));
	}

	@Test
	void shouldRejectPurchaseWithoutSeats() {
		assertThatExceptionOfType(InvalidSeatQuantityException.class)
				.isThrownBy(() -> vipScreening().sellSeats(Set.of(), CURRENT_TIME));
	}

	@Test
	void shouldAcceptTenSeatsAndRejectElevenSeats() {
		Set<SeatCode> tenSeats = seats("A1", "A2", "A3", "A4", "A5", "A6", "A7", "A8", "B1", "B2");
		Set<SeatCode> elevenSeats = new HashSet<>(tenSeats);
		elevenSeats.add(SeatCode.parse("B3"));

		assertThatExceptionOfType(InvalidSeatQuantityException.class)
				.isThrownBy(() -> vipScreening().sellSeats(elevenSeats, CURRENT_TIME));
		assertThat(vipScreening().sellSeats(tenSeats, CURRENT_TIME)).isEqualTo(Money.usd("120.00"));
	}

	@ParameterizedTest
	@ValueSource(strings = {"", "A", "A0", "7F", "a1", "A100"})
	void shouldRejectMalformedSeatCode(String seatCode) {
		assertThatIllegalArgumentException().isThrownBy(() -> SeatCode.parse(seatCode));
	}

}

package dev.jpap.cinema_booking_cqrs.domain;

import dev.jpap.cinema_booking_cqrs.domain.catalog.Auditorium;
import dev.jpap.cinema_booking_cqrs.domain.catalog.AuditoriumId;
import dev.jpap.cinema_booking_cqrs.domain.catalog.CinemaComplexId;
import dev.jpap.cinema_booking_cqrs.domain.catalog.MovieId;
import dev.jpap.cinema_booking_cqrs.domain.catalog.ScreeningFormat;
import dev.jpap.cinema_booking_cqrs.domain.catalog.SeatLayout;
import dev.jpap.cinema_booking_cqrs.domain.purchase.CustomerId;
import dev.jpap.cinema_booking_cqrs.domain.screening.Screening;
import dev.jpap.cinema_booking_cqrs.domain.screening.ScreeningId;
import dev.jpap.cinema_booking_cqrs.domain.screening.SeatCode;

import java.time.Duration;
import java.time.Instant;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

public final class DomainFixtures {

	public static final Instant CURRENT_TIME = Instant.parse("2030-05-10T15:00:00Z");
	public static final Instant SCREENING_START = CURRENT_TIME.plus(Duration.ofHours(5));
	public static final CustomerId CUSTOMER_ID = new CustomerId(1);

	private DomainFixtures() {
	}

	public static Auditorium vipAuditorium() {
		return new Auditorium(
				new AuditoriumId(4), new CinemaComplexId(1), "Sala 4", ScreeningFormat.VIP, new SeatLayout(4, 8));
	}

	public static Screening scheduledScreening() {
		return Screening.schedule(
				new ScreeningId(1000), new MovieId(2), vipAuditorium(), SCREENING_START, CURRENT_TIME);
	}

	public static Set<SeatCode> seats(String... seatCodes) {
		return Arrays.stream(seatCodes).map(SeatCode::parse).collect(Collectors.toSet());
	}

}

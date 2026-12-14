package dev.jpap.cinema_booking_cqrs.infrastructure.readmodel;

import dev.jpap.cinema_booking_cqrs.application.projection.ScreeningSnapshot;

import java.math.BigDecimal;
import java.time.Instant;

record SeatMapLayout(
		long screeningId,
		String movieTitle,
		String cinemaComplexName,
		String auditoriumName,
		String screeningFormat,
		Instant startsAt,
		BigDecimal seatPrice,
		int rowCount,
		int seatsPerRow) {

	static SeatMapLayout of(ScreeningSnapshot screening) {
		return new SeatMapLayout(
				screening.screeningId(),
				screening.movieTitle(),
				screening.cinemaComplexName(),
				screening.auditoriumName(),
				screening.screeningFormat(),
				screening.startsAt(),
				screening.seatPrice(),
				screening.rowCount(),
				screening.seatsPerRow());
	}

}

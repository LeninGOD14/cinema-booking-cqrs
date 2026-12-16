package dev.jpap.cinema_booking_cqrs.infrastructure.readmodel;

import java.math.BigDecimal;
import java.time.Instant;

public record SeatMapLayout(
		long screeningId,
		String movieTitle,
		String cinemaComplexName,
		String auditoriumName,
		String screeningFormat,
		Instant startsAt,
		BigDecimal seatPrice,
		int rowCount,
		int seatsPerRow) {
}

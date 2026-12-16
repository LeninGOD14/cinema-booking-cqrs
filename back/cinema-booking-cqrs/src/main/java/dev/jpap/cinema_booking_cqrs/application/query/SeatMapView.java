package dev.jpap.cinema_booking_cqrs.application.query;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record SeatMapView(
		long screeningId,
		String movieTitle,
		String cinemaComplexName,
		String auditoriumName,
		String screeningFormat,
		Instant startsAt,
		BigDecimal seatPrice,
		int rowCount,
		int seatsPerRow,
		List<String> takenSeats) {
}

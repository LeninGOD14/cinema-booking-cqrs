package dev.jpap.cinema_booking_cqrs.application.query;

import java.math.BigDecimal;
import java.time.Instant;

public record ScreeningShowtimeView(
		long screeningId,
		String auditoriumName,
		String screeningFormat,
		Instant startsAt,
		BigDecimal seatPrice,
		int availableSeats,
		int totalSeats) {
}

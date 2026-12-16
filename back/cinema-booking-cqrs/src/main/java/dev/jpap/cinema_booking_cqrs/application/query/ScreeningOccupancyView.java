package dev.jpap.cinema_booking_cqrs.application.query;

import java.time.Instant;

public record ScreeningOccupancyView(
		long screeningId,
		String movieTitle,
		String auditoriumName,
		Instant startsAt,
		int soldSeats,
		int totalSeats) {
}

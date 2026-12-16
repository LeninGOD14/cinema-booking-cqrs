package dev.jpap.cinema_booking_cqrs.application.query;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record CinemaComplexBoxOfficeView(
		long cinemaComplexId,
		String cinemaComplexName,
		int soldTickets,
		BigDecimal revenue,
		Instant generatedAt,
		List<ScreeningOccupancyView> screenings) {
}

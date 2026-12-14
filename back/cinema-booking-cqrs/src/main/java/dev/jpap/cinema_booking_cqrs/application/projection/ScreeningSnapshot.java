package dev.jpap.cinema_booking_cqrs.application.projection;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record ScreeningSnapshot(
		long screeningId,
		long movieId,
		String movieTitle,
		int durationInMinutes,
		String ageRating,
		List<String> genres,
		long cinemaComplexId,
		String cinemaComplexName,
		String auditoriumName,
		String screeningFormat,
		Instant startsAt,
		BigDecimal seatPrice,
		int rowCount,
		int seatsPerRow,
		List<String> takenSeats) {

	public int totalSeats() {
		return rowCount * seatsPerRow;
	}

}

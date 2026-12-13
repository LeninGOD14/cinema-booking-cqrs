package dev.jpap.cinema_booking_cqrs.application.query;

import java.util.List;

public record MovieShowtimesView(
		long movieId,
		String title,
		int durationInMinutes,
		String ageRating,
		List<String> genres,
		List<ScreeningShowtimeView> screenings) {
}

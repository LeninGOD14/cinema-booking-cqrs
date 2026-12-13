package dev.jpap.cinema_booking_cqrs.domain.catalog;

import java.util.List;

public record Movie(MovieId id, String title, int durationInMinutes, String ageRating, List<String> genres) {

	public Movie {
		genres = List.copyOf(genres);
	}

}

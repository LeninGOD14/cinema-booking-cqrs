package dev.jpap.cinema_booking_cqrs.domain.exception;

import dev.jpap.cinema_booking_cqrs.domain.catalog.MovieId;

public class MovieNotFoundException extends ResourceNotFoundException {

	public MovieNotFoundException(MovieId movieId) {
		super("Movie not found: " + movieId.value());
	}

}

package dev.jpap.cinema_booking_cqrs.application.query;

import java.util.Optional;

public interface MovieRatingQueryPort {

	Optional<MovieRatingView> findMovieRating(long movieId);
}

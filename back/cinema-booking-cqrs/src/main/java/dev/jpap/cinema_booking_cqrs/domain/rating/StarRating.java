package dev.jpap.cinema_booking_cqrs.domain.rating;

import dev.jpap.cinema_booking_cqrs.domain.exception.InvalidStarRatingException;

public record StarRating(int value) {

	private static final int MINIMUM_STARS = 1;
	private static final int MAXIMUM_STARS = 5;

	public StarRating {
		if (value < MINIMUM_STARS || value > MAXIMUM_STARS) {
			throw new InvalidStarRatingException(value);
		}
	}
}

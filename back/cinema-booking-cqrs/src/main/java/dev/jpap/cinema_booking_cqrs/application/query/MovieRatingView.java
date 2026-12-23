package dev.jpap.cinema_booking_cqrs.application.query;

import java.math.BigDecimal;
import java.util.List;

public record MovieRatingView(
		long movieId,
		String title,
		BigDecimal averageStars,
		int ratingCount,
		List<CustomerRatingView> ratings) {
}

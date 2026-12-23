package dev.jpap.cinema_booking_cqrs.application.diagnostics;

import dev.jpap.cinema_booking_cqrs.application.query.CustomerRatingView;

import java.math.BigDecimal;
import java.util.List;

public record MovieRatingConsistencyView(
		long movieId,
		boolean consistent,
		BigDecimal postgresAverageStars,
		BigDecimal redisAverageStars,
		List<CustomerRatingView> postgresRatings,
		List<CustomerRatingView> redisRatings,
		List<Long> differingCustomerIds) {
}

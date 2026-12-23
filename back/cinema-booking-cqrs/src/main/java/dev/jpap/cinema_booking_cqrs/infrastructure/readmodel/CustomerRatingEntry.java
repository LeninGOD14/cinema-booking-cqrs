package dev.jpap.cinema_booking_cqrs.infrastructure.readmodel;

import dev.jpap.cinema_booking_cqrs.application.query.CustomerRatingView;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

public record CustomerRatingEntry(long customerId, int stars, long ratedAtInMicroseconds) {

	public static CustomerRatingEntry ratedAt(Instant ratedAt, long customerId, int stars) {
		return new CustomerRatingEntry(customerId, stars, ChronoUnit.MICROS.between(Instant.EPOCH, ratedAt));
	}

	CustomerRatingView toView() {
		return new CustomerRatingView(
				customerId, stars, Instant.EPOCH.plus(ratedAtInMicroseconds, ChronoUnit.MICROS));
	}
}

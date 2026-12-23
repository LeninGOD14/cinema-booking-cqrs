package dev.jpap.cinema_booking_cqrs.application.query;

import java.time.Instant;

public record CustomerRatingView(long customerId, int stars, Instant ratedAt) {
}

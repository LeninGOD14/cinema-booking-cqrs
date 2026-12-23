package dev.jpap.cinema_booking_cqrs.application.query;

import java.math.BigDecimal;

public record TopRatedMovieView(long movieId, String title, BigDecimal averageStars, int ratingCount) {
}

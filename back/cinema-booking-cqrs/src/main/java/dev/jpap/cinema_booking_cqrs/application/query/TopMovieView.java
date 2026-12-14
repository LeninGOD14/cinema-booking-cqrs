package dev.jpap.cinema_booking_cqrs.application.query;

public record TopMovieView(long movieId, String title, int soldTickets) {
}

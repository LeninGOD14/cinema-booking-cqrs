package dev.jpap.cinema_booking_cqrs.application.query;

public record CinemaComplexView(long cinemaComplexId, String name, String city, String address) {
}

package dev.jpap.cinema_booking_cqrs.domain.catalog;

public record CinemaComplex(CinemaComplexId id, CityId cityId, String name, String address) {
}

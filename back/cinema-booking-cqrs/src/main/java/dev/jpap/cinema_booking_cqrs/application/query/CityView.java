package dev.jpap.cinema_booking_cqrs.application.query;

import java.util.List;

public record CityView(long cityId, String name, List<CinemaComplexView> cinemaComplexes) {
}

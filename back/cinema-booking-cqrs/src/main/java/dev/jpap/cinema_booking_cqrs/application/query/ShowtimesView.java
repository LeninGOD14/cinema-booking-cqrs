package dev.jpap.cinema_booking_cqrs.application.query;

import java.time.LocalDate;
import java.util.List;

public record ShowtimesView(long cinemaComplexId, LocalDate date, List<MovieShowtimesView> movies) {
}

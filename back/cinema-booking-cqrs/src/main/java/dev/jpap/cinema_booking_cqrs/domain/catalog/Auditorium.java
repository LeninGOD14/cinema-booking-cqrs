package dev.jpap.cinema_booking_cqrs.domain.catalog;

public record Auditorium(
		AuditoriumId id,
		CinemaComplexId cinemaComplexId,
		String name,
		ScreeningFormat screeningFormat,
		SeatLayout seatLayout) {
}

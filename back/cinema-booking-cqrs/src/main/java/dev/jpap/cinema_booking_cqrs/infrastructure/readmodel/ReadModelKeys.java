package dev.jpap.cinema_booking_cqrs.infrastructure.readmodel;

import java.time.LocalDate;

final class ReadModelKeys {

	static final String EVERY_KEY_PATTERN = "cinema:*";
	static final String CINEMA_COMPLEXES = "cinema:cinema-complexes";
	static final String MOVIE_TITLES = "cinema:movie-titles";
	static final String RECENT_LAGS = "cinema:synchronization:recent-lags";

	private ReadModelKeys() {
	}

	static String showtimes(long cinemaComplexId, LocalDate date) {
		return "cinema:showtimes:%d:%s".formatted(cinemaComplexId, date);
	}

	static String seatMapLayout(long screeningId) {
		return "cinema:seat-map:%d:layout".formatted(screeningId);
	}

	static String takenSeats(long screeningId) {
		return "cinema:seat-map:%d:taken-seats".formatted(screeningId);
	}

	static String customerTickets(long customerId) {
		return "cinema:customer-tickets:%d".formatted(customerId);
	}

	static String topMovies(LocalDate date) {
		return "cinema:top-movies:%s".formatted(date);
	}

	static String topMoviesCountedPurchases(LocalDate date) {
		return "cinema:top-movies:%s:counted-purchases".formatted(date);
	}

	static String boxOfficeReport(LocalDate date) {
		return "cinema:box-office-report:%s".formatted(date);
	}

}

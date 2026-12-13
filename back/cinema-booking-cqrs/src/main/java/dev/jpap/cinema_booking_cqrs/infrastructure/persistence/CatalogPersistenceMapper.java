package dev.jpap.cinema_booking_cqrs.infrastructure.persistence;

import dev.jpap.cinema_booking_cqrs.domain.catalog.Auditorium;
import dev.jpap.cinema_booking_cqrs.domain.catalog.AuditoriumId;
import dev.jpap.cinema_booking_cqrs.domain.catalog.CinemaComplexId;
import dev.jpap.cinema_booking_cqrs.domain.catalog.Movie;
import dev.jpap.cinema_booking_cqrs.domain.catalog.MovieId;
import dev.jpap.cinema_booking_cqrs.domain.catalog.SeatLayout;

import java.util.List;

final class CatalogPersistenceMapper {

	private CatalogPersistenceMapper() {
	}

	static Auditorium toDomain(AuditoriumJpaEntity auditorium) {
		return new Auditorium(
				new AuditoriumId(auditorium.id()),
				new CinemaComplexId(auditorium.cinemaComplexId()),
				auditorium.name(),
				auditorium.screeningFormat(),
				new SeatLayout(auditorium.rowCount(), auditorium.seatsPerRow()));
	}

	static Movie toDomain(MovieJpaEntity movie) {
		return new Movie(
				new MovieId(movie.id()),
				movie.title(),
				movie.durationInMinutes(),
				movie.ageRating(),
				List.of(movie.genres()));
	}

}

package dev.jpap.cinema_booking_cqrs.infrastructure.persistence;

import dev.jpap.cinema_booking_cqrs.domain.catalog.MovieId;
import dev.jpap.cinema_booking_cqrs.domain.screening.Screening;
import dev.jpap.cinema_booking_cqrs.domain.screening.ScreeningId;
import dev.jpap.cinema_booking_cqrs.domain.shared.Money;

final class ScreeningPersistenceMapper {

	private ScreeningPersistenceMapper() {
	}

	static Screening toDomain(ScreeningJpaEntity screening) {
		return Screening.restore(
				new ScreeningId(screening.id()),
				new MovieId(screening.movieId()),
				CatalogPersistenceMapper.toDomain(screening.auditorium()),
				screening.startsAt(),
				screening.screeningFormat(),
				Money.usd(screening.seatPrice()),
				SeatCodePersistenceMapper.toDomain(screening.soldSeatCodes()));
	}

	static ScreeningJpaEntity toNewEntity(Screening screening, AuditoriumJpaEntity auditorium) {
		return new ScreeningJpaEntity(
				screening.id().value(),
				screening.movieId().value(),
				auditorium,
				screening.startsAt(),
				screening.screeningFormat(),
				screening.seatPrice().amount());
	}

}

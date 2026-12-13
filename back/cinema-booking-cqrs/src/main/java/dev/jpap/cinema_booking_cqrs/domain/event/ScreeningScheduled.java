package dev.jpap.cinema_booking_cqrs.domain.event;

import dev.jpap.cinema_booking_cqrs.domain.catalog.AuditoriumId;
import dev.jpap.cinema_booking_cqrs.domain.catalog.CinemaComplexId;
import dev.jpap.cinema_booking_cqrs.domain.catalog.MovieId;
import dev.jpap.cinema_booking_cqrs.domain.catalog.ScreeningFormat;
import dev.jpap.cinema_booking_cqrs.domain.screening.ScreeningId;
import dev.jpap.cinema_booking_cqrs.domain.shared.DomainEvent;
import dev.jpap.cinema_booking_cqrs.domain.shared.Money;

import java.time.Instant;
import java.util.UUID;

public record ScreeningScheduled(
		UUID eventId,
		Instant occurredAt,
		ScreeningId screeningId,
		MovieId movieId,
		AuditoriumId auditoriumId,
		CinemaComplexId cinemaComplexId,
		Instant startsAt,
		ScreeningFormat screeningFormat,
		Money seatPrice) implements DomainEvent {

	@Override
	public String aggregateId() {
		return Long.toString(screeningId.value());
	}

}

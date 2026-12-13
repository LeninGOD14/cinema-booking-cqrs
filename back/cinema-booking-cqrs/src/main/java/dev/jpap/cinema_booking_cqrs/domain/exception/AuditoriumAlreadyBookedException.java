package dev.jpap.cinema_booking_cqrs.domain.exception;

import dev.jpap.cinema_booking_cqrs.domain.catalog.AuditoriumId;

import java.time.Instant;

public class AuditoriumAlreadyBookedException extends ConflictingStateException {

	public AuditoriumAlreadyBookedException(AuditoriumId auditoriumId, Instant startsAt) {
		super("Auditorium " + auditoriumId.value() + " already has a screening at " + startsAt);
	}

}

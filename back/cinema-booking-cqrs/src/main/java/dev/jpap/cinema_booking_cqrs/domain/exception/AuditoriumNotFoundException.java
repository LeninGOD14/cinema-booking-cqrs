package dev.jpap.cinema_booking_cqrs.domain.exception;

import dev.jpap.cinema_booking_cqrs.domain.catalog.AuditoriumId;

public class AuditoriumNotFoundException extends ResourceNotFoundException {

	public AuditoriumNotFoundException(AuditoriumId auditoriumId) {
		super("Auditorium not found: " + auditoriumId.value());
	}

}

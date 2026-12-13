package dev.jpap.cinema_booking_cqrs.domain.exception;

import dev.jpap.cinema_booking_cqrs.domain.screening.ScreeningId;

public class ScreeningNotFoundException extends ResourceNotFoundException {

	public ScreeningNotFoundException(ScreeningId screeningId) {
		super("Screening not found: " + screeningId.value());
	}

}

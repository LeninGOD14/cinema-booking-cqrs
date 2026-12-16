package dev.jpap.cinema_booking_cqrs.domain.exception;

import dev.jpap.cinema_booking_cqrs.domain.screening.ScreeningId;

public class ScreeningAlreadyStartedException extends BusinessRuleViolationException {

	public ScreeningAlreadyStartedException(ScreeningId screeningId) {
		super("Screening already started: " + screeningId.value());
	}

}

package dev.jpap.cinema_booking_cqrs.domain.exception;

import java.time.Instant;

public class ScreeningNotInFutureException extends BusinessRuleViolationException {

	public ScreeningNotInFutureException(Instant startsAt) {
		super("Screening must start in the future but starts at " + startsAt);
	}

}

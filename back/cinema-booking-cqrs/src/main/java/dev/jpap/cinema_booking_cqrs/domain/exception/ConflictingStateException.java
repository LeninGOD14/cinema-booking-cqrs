package dev.jpap.cinema_booking_cqrs.domain.exception;

public abstract class ConflictingStateException extends BusinessRuleViolationException {

	protected ConflictingStateException(String message) {
		super(message);
	}

}

package dev.jpap.cinema_booking_cqrs.domain.exception;

public abstract class ResourceNotFoundException extends BusinessRuleViolationException {

	protected ResourceNotFoundException(String message) {
		super(message);
	}

}

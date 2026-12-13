package dev.jpap.cinema_booking_cqrs.domain.exception;

public class InvalidSeatCodeException extends BusinessRuleViolationException {

	public InvalidSeatCodeException(String text) {
		super("Invalid seat code: " + text);
	}

}

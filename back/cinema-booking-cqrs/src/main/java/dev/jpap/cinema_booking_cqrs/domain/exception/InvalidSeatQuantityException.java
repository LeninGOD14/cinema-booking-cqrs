package dev.jpap.cinema_booking_cqrs.domain.exception;

public class InvalidSeatQuantityException extends BusinessRuleViolationException {

	public InvalidSeatQuantityException(int seatQuantity) {
		super("A purchase must include between 1 and 10 seats but had " + seatQuantity);
	}

}

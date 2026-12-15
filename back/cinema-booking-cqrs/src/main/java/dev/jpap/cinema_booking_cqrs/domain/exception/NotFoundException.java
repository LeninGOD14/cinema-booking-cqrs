package dev.jpap.cinema_booking_cqrs.domain.exception;

public class NotFoundException extends RuntimeException {

	public NotFoundException(String resourceName, Object identifier) {
		super(resourceName + " not found: " + identifier);
	}

}

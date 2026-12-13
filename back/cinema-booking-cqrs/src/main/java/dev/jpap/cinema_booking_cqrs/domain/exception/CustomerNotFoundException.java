package dev.jpap.cinema_booking_cqrs.domain.exception;

import dev.jpap.cinema_booking_cqrs.domain.purchase.CustomerId;

public class CustomerNotFoundException extends ResourceNotFoundException {

	public CustomerNotFoundException(CustomerId customerId) {
		super("Customer not found: " + customerId.value());
	}

}

package dev.jpap.cinema_booking_cqrs.domain.port;

import dev.jpap.cinema_booking_cqrs.domain.purchase.CustomerId;

public interface CustomerRepository {

	boolean exists(CustomerId customerId);

}

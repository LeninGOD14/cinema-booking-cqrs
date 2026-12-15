package dev.jpap.cinema_booking_cqrs.domain.exception;

import dev.jpap.cinema_booking_cqrs.domain.screening.SeatCode;

import java.util.Collection;

public class SeatAlreadyTakenException extends BusinessRuleViolationException {

	public SeatAlreadyTakenException(Collection<SeatCode> seats) {
		super("Seats already taken: " + seats);
	}

}

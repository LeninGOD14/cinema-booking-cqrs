package dev.jpap.cinema_booking_cqrs.domain.exception;

import dev.jpap.cinema_booking_cqrs.domain.screening.SeatCode;

import java.util.Collection;

public class SeatNotInAuditoriumException extends BusinessRuleViolationException {

	public SeatNotInAuditoriumException(Collection<SeatCode> seats) {
		super("Seats not in auditorium: " + seats);
	}

}

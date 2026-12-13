package dev.jpap.cinema_booking_cqrs.domain.exception;

import dev.jpap.cinema_booking_cqrs.domain.screening.ScreeningId;

public class ConcurrentScreeningUpdateException extends ConflictingStateException {

	public ConcurrentScreeningUpdateException(ScreeningId screeningId) {
		super("Screening was updated concurrently: " + screeningId.value());
	}

}

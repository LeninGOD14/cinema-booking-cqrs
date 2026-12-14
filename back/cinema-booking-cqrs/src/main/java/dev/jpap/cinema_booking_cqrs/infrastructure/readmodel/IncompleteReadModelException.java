package dev.jpap.cinema_booking_cqrs.infrastructure.readmodel;

class IncompleteReadModelException extends RuntimeException {

	IncompleteReadModelException(String missingEntry) {
		super("Read model is missing " + missingEntry);
	}

}

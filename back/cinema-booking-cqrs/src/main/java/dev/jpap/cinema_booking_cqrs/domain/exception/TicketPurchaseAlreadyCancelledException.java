package dev.jpap.cinema_booking_cqrs.domain.exception;

import dev.jpap.cinema_booking_cqrs.domain.purchase.TicketPurchaseId;

public class TicketPurchaseAlreadyCancelledException extends ConflictingStateException {

	public TicketPurchaseAlreadyCancelledException(TicketPurchaseId ticketPurchaseId) {
		super("Ticket purchase already cancelled: " + ticketPurchaseId.value());
	}

}

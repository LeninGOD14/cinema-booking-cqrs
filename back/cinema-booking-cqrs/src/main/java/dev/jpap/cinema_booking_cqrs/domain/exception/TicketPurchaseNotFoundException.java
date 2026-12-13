package dev.jpap.cinema_booking_cqrs.domain.exception;

import dev.jpap.cinema_booking_cqrs.domain.purchase.TicketPurchaseId;

public class TicketPurchaseNotFoundException extends ResourceNotFoundException {

	public TicketPurchaseNotFoundException(TicketPurchaseId ticketPurchaseId) {
		super("Ticket purchase not found: " + ticketPurchaseId.value());
	}

}

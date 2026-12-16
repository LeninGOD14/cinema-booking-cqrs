package dev.jpap.cinema_booking_cqrs.domain.exception;

import dev.jpap.cinema_booking_cqrs.domain.purchase.TicketPurchaseId;

public class CancellationDeadlineExceededException extends BusinessRuleViolationException {

	public CancellationDeadlineExceededException(TicketPurchaseId ticketPurchaseId) {
		super("Cancellation deadline exceeded for ticket purchase " + ticketPurchaseId.value());
	}

}

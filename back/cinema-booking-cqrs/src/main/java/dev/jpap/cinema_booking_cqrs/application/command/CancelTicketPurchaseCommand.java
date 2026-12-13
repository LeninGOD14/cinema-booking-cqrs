package dev.jpap.cinema_booking_cqrs.application.command;

import dev.jpap.cinema_booking_cqrs.domain.purchase.TicketPurchaseId;

public record CancelTicketPurchaseCommand(TicketPurchaseId ticketPurchaseId) {
}

package dev.jpap.cinema_booking_cqrs.infrastructure.web.command;

import jakarta.validation.constraints.NotNull;

import java.util.List;

record PurchaseTicketsRequest(
		@NotNull Long screeningId,
		@NotNull Long customerId,
		@NotNull List<@NotNull String> seatCodes) {
}

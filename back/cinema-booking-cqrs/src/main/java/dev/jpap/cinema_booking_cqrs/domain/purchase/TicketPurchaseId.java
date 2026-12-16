package dev.jpap.cinema_booking_cqrs.domain.purchase;

import java.util.UUID;

public record TicketPurchaseId(UUID value) {

	private static final int ABBREVIATED_LENGTH = 4;

	public static TicketPurchaseId generate() {
		return new TicketPurchaseId(UUID.randomUUID());
	}

	public String abbreviated() {
		return value.toString().substring(0, ABBREVIATED_LENGTH);
	}

}

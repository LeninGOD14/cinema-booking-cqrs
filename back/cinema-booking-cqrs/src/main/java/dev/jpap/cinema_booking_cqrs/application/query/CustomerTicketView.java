package dev.jpap.cinema_booking_cqrs.application.query;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record CustomerTicketView(
		UUID ticketPurchaseId,
		String status,
		long screeningId,
		String movieTitle,
		String cinemaComplexName,
		String auditoriumName,
		String screeningFormat,
		Instant startsAt,
		List<String> seatCodes,
		BigDecimal total,
		Instant purchasedAt) {
}

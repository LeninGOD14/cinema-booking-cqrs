package dev.jpap.cinema_booking_cqrs.domain.event;

import dev.jpap.cinema_booking_cqrs.domain.catalog.CinemaComplexId;
import dev.jpap.cinema_booking_cqrs.domain.catalog.MovieId;
import dev.jpap.cinema_booking_cqrs.domain.purchase.CustomerId;
import dev.jpap.cinema_booking_cqrs.domain.purchase.TicketPurchaseId;
import dev.jpap.cinema_booking_cqrs.domain.screening.ScreeningId;
import dev.jpap.cinema_booking_cqrs.domain.screening.SeatCode;
import dev.jpap.cinema_booking_cqrs.domain.shared.DomainEvent;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record TicketPurchaseCancelled(
		UUID eventId,
		Instant occurredAt,
		TicketPurchaseId ticketPurchaseId,
		ScreeningId screeningId,
		CustomerId customerId,
		MovieId movieId,
		CinemaComplexId cinemaComplexId,
		Instant startsAt,
		Instant purchasedAt,
		List<SeatCode> releasedSeats) implements DomainEvent {

	@Override
	public String aggregateId() {
		return ticketPurchaseId.value().toString();
	}

}

package dev.jpap.cinema_booking_cqrs.domain.purchase;

import dev.jpap.cinema_booking_cqrs.domain.event.TicketPurchaseCancelled;
import dev.jpap.cinema_booking_cqrs.domain.event.TicketsPurchased;
import dev.jpap.cinema_booking_cqrs.domain.exception.CancellationDeadlineExceededException;
import dev.jpap.cinema_booking_cqrs.domain.exception.TicketPurchaseAlreadyCancelledException;
import dev.jpap.cinema_booking_cqrs.domain.screening.Screening;
import dev.jpap.cinema_booking_cqrs.domain.screening.ScreeningId;
import dev.jpap.cinema_booking_cqrs.domain.screening.SeatCode;
import dev.jpap.cinema_booking_cqrs.domain.shared.AggregateRoot;
import dev.jpap.cinema_booking_cqrs.domain.shared.Money;

import java.time.Duration;
import java.time.Instant;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.UUID;

public class TicketPurchase extends AggregateRoot {

	private static final Duration CANCELLATION_NOTICE = Duration.ofHours(2);

	private final TicketPurchaseId id;
	private final CustomerId customerId;
	private final ScreeningId screeningId;
	private final SortedSet<SeatCode> seats;
	private final Money total;
	private final Instant purchasedAt;
	private TicketPurchaseStatus status;

	private TicketPurchase(
			TicketPurchaseId id,
			CustomerId customerId,
			ScreeningId screeningId,
			Collection<SeatCode> seats,
			Money total,
			Instant purchasedAt,
			TicketPurchaseStatus status) {
		this.id = id;
		this.customerId = customerId;
		this.screeningId = screeningId;
		this.seats = Collections.unmodifiableSortedSet(new TreeSet<>(seats));
		this.total = total;
		this.purchasedAt = purchasedAt;
		this.status = status;
	}

	public static TicketPurchase purchaseSeats(
			TicketPurchaseId id,
			CustomerId customerId,
			Screening screening,
			Set<SeatCode> requestedSeats,
			Instant currentTime) {
		Money total = screening.sellSeats(requestedSeats, currentTime);
		TicketPurchase ticketPurchase = new TicketPurchase(
				id, customerId, screening.id(), requestedSeats, total, currentTime, TicketPurchaseStatus.CONFIRMED);
		ticketPurchase.registerEvent(new TicketsPurchased(
				UUID.randomUUID(),
				currentTime,
				id,
				screening.id(),
				customerId,
				screening.movieId(),
				screening.cinemaComplexId(),
				screening.startsAt(),
				List.copyOf(ticketPurchase.seats),
				total));
		return ticketPurchase;
	}

	public static TicketPurchase restore(
			TicketPurchaseId id,
			CustomerId customerId,
			ScreeningId screeningId,
			Collection<SeatCode> seats,
			Money total,
			Instant purchasedAt,
			TicketPurchaseStatus status) {
		return new TicketPurchase(id, customerId, screeningId, seats, total, purchasedAt, status);
	}

	public void cancel(Screening screening, Instant currentTime) {
		if (!screening.id().equals(screeningId)) {
			throw new IllegalArgumentException("Ticket purchase belongs to a different screening");
		}
		if (status == TicketPurchaseStatus.CANCELLED) {
			throw new TicketPurchaseAlreadyCancelledException(id);
		}
		if (currentTime.isAfter(screening.startsAt().minus(CANCELLATION_NOTICE))) {
			throw new CancellationDeadlineExceededException(id);
		}
		screening.releaseSeats(seats);
		status = TicketPurchaseStatus.CANCELLED;
		registerEvent(new TicketPurchaseCancelled(
				UUID.randomUUID(),
				currentTime,
				id,
				screeningId,
				customerId,
				screening.movieId(),
				screening.cinemaComplexId(),
				screening.startsAt(),
				purchasedAt,
				List.copyOf(seats)));
	}

	public TicketPurchaseId id() {
		return id;
	}

	public CustomerId customerId() {
		return customerId;
	}

	public ScreeningId screeningId() {
		return screeningId;
	}

	public SortedSet<SeatCode> seats() {
		return seats;
	}

	public Money total() {
		return total;
	}

	public Instant purchasedAt() {
		return purchasedAt;
	}

	public TicketPurchaseStatus status() {
		return status;
	}

}

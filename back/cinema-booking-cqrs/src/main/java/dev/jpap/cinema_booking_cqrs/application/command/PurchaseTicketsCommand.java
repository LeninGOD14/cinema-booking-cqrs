package dev.jpap.cinema_booking_cqrs.application.command;

import dev.jpap.cinema_booking_cqrs.domain.purchase.CustomerId;
import dev.jpap.cinema_booking_cqrs.domain.screening.ScreeningId;
import dev.jpap.cinema_booking_cqrs.domain.screening.SeatCode;

import java.util.Collection;
import java.util.Collections;
import java.util.SortedSet;
import java.util.TreeSet;

public record PurchaseTicketsCommand(ScreeningId screeningId, CustomerId customerId, SortedSet<SeatCode> seats) {

	public PurchaseTicketsCommand(ScreeningId screeningId, CustomerId customerId, Collection<SeatCode> seats) {
		this(screeningId, customerId, Collections.unmodifiableSortedSet(new TreeSet<>(seats)));
	}

}

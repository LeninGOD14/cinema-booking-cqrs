package dev.jpap.cinema_booking_cqrs.domain.port;

import dev.jpap.cinema_booking_cqrs.domain.purchase.TicketPurchase;
import dev.jpap.cinema_booking_cqrs.domain.purchase.TicketPurchaseId;

import java.util.Optional;

public interface TicketPurchaseRepository {

	Optional<TicketPurchase> findById(TicketPurchaseId ticketPurchaseId);

	void save(TicketPurchase ticketPurchase);

}

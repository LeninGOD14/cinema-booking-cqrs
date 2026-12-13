package dev.jpap.cinema_booking_cqrs.infrastructure.persistence;

import dev.jpap.cinema_booking_cqrs.domain.purchase.CustomerId;
import dev.jpap.cinema_booking_cqrs.domain.purchase.TicketPurchase;
import dev.jpap.cinema_booking_cqrs.domain.purchase.TicketPurchaseId;
import dev.jpap.cinema_booking_cqrs.domain.screening.ScreeningId;
import dev.jpap.cinema_booking_cqrs.domain.shared.Money;

final class TicketPurchasePersistenceMapper {

	private TicketPurchasePersistenceMapper() {
	}

	static TicketPurchase toDomain(TicketPurchaseJpaEntity ticketPurchase) {
		return TicketPurchase.restore(
				new TicketPurchaseId(ticketPurchase.id()),
				new CustomerId(ticketPurchase.customerId()),
				new ScreeningId(ticketPurchase.screeningId()),
				SeatCodePersistenceMapper.toDomain(ticketPurchase.seatCodes()),
				Money.usd(ticketPurchase.total()),
				ticketPurchase.purchasedAt(),
				ticketPurchase.status());
	}

	static TicketPurchaseJpaEntity toNewEntity(TicketPurchase ticketPurchase) {
		return new TicketPurchaseJpaEntity(
				ticketPurchase.id().value(),
				ticketPurchase.customerId().value(),
				ticketPurchase.screeningId().value(),
				ticketPurchase.total().amount(),
				ticketPurchase.status(),
				ticketPurchase.purchasedAt(),
				SeatCodePersistenceMapper.toColumnTexts(ticketPurchase.seats()));
	}

}

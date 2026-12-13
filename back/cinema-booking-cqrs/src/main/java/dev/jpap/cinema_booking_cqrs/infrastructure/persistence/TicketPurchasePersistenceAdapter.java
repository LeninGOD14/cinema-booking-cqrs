package dev.jpap.cinema_booking_cqrs.infrastructure.persistence;

import dev.jpap.cinema_booking_cqrs.domain.port.TicketPurchaseRepository;
import dev.jpap.cinema_booking_cqrs.domain.purchase.TicketPurchase;
import dev.jpap.cinema_booking_cqrs.domain.purchase.TicketPurchaseId;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
class TicketPurchasePersistenceAdapter implements TicketPurchaseRepository {

	private final TicketPurchaseJpaRepository ticketPurchaseJpaRepository;

	TicketPurchasePersistenceAdapter(TicketPurchaseJpaRepository ticketPurchaseJpaRepository) {
		this.ticketPurchaseJpaRepository = ticketPurchaseJpaRepository;
	}

	@Override
	public Optional<TicketPurchase> findById(TicketPurchaseId ticketPurchaseId) {
		return ticketPurchaseJpaRepository.findById(ticketPurchaseId.value())
				.map(TicketPurchasePersistenceMapper::toDomain);
	}

	@Override
	public void save(TicketPurchase ticketPurchase) {
		ticketPurchaseJpaRepository.findById(ticketPurchase.id().value()).ifPresentOrElse(
				storedTicketPurchase -> storedTicketPurchase.changeStatus(ticketPurchase.status()),
				() -> ticketPurchaseJpaRepository.save(TicketPurchasePersistenceMapper.toNewEntity(ticketPurchase)));
	}

}

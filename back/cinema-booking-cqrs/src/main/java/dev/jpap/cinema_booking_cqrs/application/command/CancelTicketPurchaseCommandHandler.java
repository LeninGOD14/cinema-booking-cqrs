package dev.jpap.cinema_booking_cqrs.application.command;

import dev.jpap.cinema_booking_cqrs.application.correlation.CorrelationContext;
import dev.jpap.cinema_booking_cqrs.domain.exception.ScreeningNotFoundException;
import dev.jpap.cinema_booking_cqrs.domain.exception.TicketPurchaseNotFoundException;
import dev.jpap.cinema_booking_cqrs.domain.port.DomainEventPublisher;
import dev.jpap.cinema_booking_cqrs.domain.port.ScreeningRepository;
import dev.jpap.cinema_booking_cqrs.domain.port.TicketPurchaseRepository;
import dev.jpap.cinema_booking_cqrs.domain.purchase.TicketPurchase;
import dev.jpap.cinema_booking_cqrs.domain.purchase.TicketPurchaseId;
import dev.jpap.cinema_booking_cqrs.domain.screening.Screening;
import org.springframework.stereotype.Component;

import java.time.Clock;

@Component
public class CancelTicketPurchaseCommandHandler {

	private final TransactionalCommandExecution commandExecution;
	private final ScreeningRepository screeningRepository;
	private final TicketPurchaseRepository ticketPurchaseRepository;
	private final DomainEventPublisher domainEventPublisher;
	private final Clock clock;

	public CancelTicketPurchaseCommandHandler(
			TransactionalCommandExecution commandExecution,
			ScreeningRepository screeningRepository,
			TicketPurchaseRepository ticketPurchaseRepository,
			DomainEventPublisher domainEventPublisher,
			Clock clock) {
		this.commandExecution = commandExecution;
		this.screeningRepository = screeningRepository;
		this.ticketPurchaseRepository = ticketPurchaseRepository;
		this.domainEventPublisher = domainEventPublisher;
		this.clock = clock;
	}

	public void cancelTicketPurchase(CancelTicketPurchaseCommand command) {
		TicketPurchaseId ticketPurchaseId = command.ticketPurchaseId();
		CorrelationContext.replaceWith(ticketPurchaseId.value().toString());
		CommandLogDescription logDescription = CommandLogDescription.withoutGeneratedIdentifier(
				"CancelTicketPurchase", "ticketPurchase=" + ticketPurchaseId.abbreviated());
		commandExecution.execute(logDescription, () -> cancelAndStore(ticketPurchaseId));
	}

	private void cancelAndStore(TicketPurchaseId ticketPurchaseId) {
		TicketPurchase ticketPurchase = ticketPurchaseRepository.findById(ticketPurchaseId)
				.orElseThrow(() -> new TicketPurchaseNotFoundException(ticketPurchaseId));
		Screening screening = screeningRepository.findById(ticketPurchase.screeningId())
				.orElseThrow(() -> new ScreeningNotFoundException(ticketPurchase.screeningId()));
		ticketPurchase.cancel(screening, clock.instant());
		screeningRepository.save(screening);
		ticketPurchaseRepository.save(ticketPurchase);
		domainEventPublisher.publish(ticketPurchase.releaseRegisteredEvents());
	}

}

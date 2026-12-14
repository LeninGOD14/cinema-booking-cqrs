package dev.jpap.cinema_booking_cqrs.application.command;

import dev.jpap.cinema_booking_cqrs.application.correlation.CorrelationContext;
import dev.jpap.cinema_booking_cqrs.domain.exception.CustomerNotFoundException;
import dev.jpap.cinema_booking_cqrs.domain.exception.ScreeningNotFoundException;
import dev.jpap.cinema_booking_cqrs.domain.port.CatalogRepository;
import dev.jpap.cinema_booking_cqrs.domain.port.DomainEventPublisher;
import dev.jpap.cinema_booking_cqrs.domain.port.ScreeningRepository;
import dev.jpap.cinema_booking_cqrs.domain.port.TicketPurchaseRepository;
import dev.jpap.cinema_booking_cqrs.domain.purchase.TicketPurchase;
import dev.jpap.cinema_booking_cqrs.domain.purchase.TicketPurchaseId;
import dev.jpap.cinema_booking_cqrs.domain.screening.Screening;
import org.springframework.stereotype.Component;

import java.time.Clock;

@Component
public class PurchaseTicketsCommandHandler {

	private final TransactionalCommandExecution commandExecution;
	private final CatalogRepository catalogRepository;
	private final ScreeningRepository screeningRepository;
	private final TicketPurchaseRepository ticketPurchaseRepository;
	private final DomainEventPublisher domainEventPublisher;
	private final Clock clock;

	public PurchaseTicketsCommandHandler(
			TransactionalCommandExecution commandExecution,
			CatalogRepository catalogRepository,
			ScreeningRepository screeningRepository,
			TicketPurchaseRepository ticketPurchaseRepository,
			DomainEventPublisher domainEventPublisher,
			Clock clock) {
		this.commandExecution = commandExecution;
		this.catalogRepository = catalogRepository;
		this.screeningRepository = screeningRepository;
		this.ticketPurchaseRepository = ticketPurchaseRepository;
		this.domainEventPublisher = domainEventPublisher;
		this.clock = clock;
	}

	public TicketPurchaseId purchaseTickets(PurchaseTicketsCommand command) {
		TicketPurchaseId ticketPurchaseId = TicketPurchaseId.generate();
		CorrelationContext.replaceWith(ticketPurchaseId.value().toString());
		CommandLogDescription logDescription = new CommandLogDescription(
				"PurchaseTickets",
				"ticketPurchase=" + ticketPurchaseId.abbreviated(),
				"screening=%d seats=%s".formatted(
						command.screeningId().value(), command.seats().toString().replace(" ", "")));
		commandExecution.execute(logDescription, () -> sellAndStore(ticketPurchaseId, command));
		return ticketPurchaseId;
	}

	private void sellAndStore(TicketPurchaseId ticketPurchaseId, PurchaseTicketsCommand command) {
		if (!catalogRepository.existsCustomer(command.customerId())) {
			throw new CustomerNotFoundException(command.customerId());
		}
		Screening screening = screeningRepository.findById(command.screeningId())
				.orElseThrow(() -> new ScreeningNotFoundException(command.screeningId()));
		TicketPurchase ticketPurchase = TicketPurchase.purchaseSeats(
				ticketPurchaseId, command.customerId(), screening, command.seats(), clock.instant());
		screeningRepository.save(screening);
		ticketPurchaseRepository.save(ticketPurchase);
		domainEventPublisher.publish(ticketPurchase.releaseRegisteredEvents());
	}

}

package dev.jpap.cinema_booking_cqrs.application.command;

import dev.jpap.cinema_booking_cqrs.application.correlation.CorrelationContext;
import dev.jpap.cinema_booking_cqrs.domain.exception.NotFoundException;
import dev.jpap.cinema_booking_cqrs.domain.port.CustomerRepository;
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
	private final CustomerRepository customerRepository;
	private final ScreeningRepository screeningRepository;
	private final TicketPurchaseRepository ticketPurchaseRepository;
	private final DomainEventPublisher domainEventPublisher;
	private final Clock clock;

	public PurchaseTicketsCommandHandler(
			TransactionalCommandExecution commandExecution,
			CustomerRepository customerRepository,
			ScreeningRepository screeningRepository,
			TicketPurchaseRepository ticketPurchaseRepository,
			DomainEventPublisher domainEventPublisher,
			Clock clock) {
		this.commandExecution = commandExecution;
		this.customerRepository = customerRepository;
		this.screeningRepository = screeningRepository;
		this.ticketPurchaseRepository = ticketPurchaseRepository;
		this.domainEventPublisher = domainEventPublisher;
		this.clock = clock;
	}

	public TicketPurchaseId purchaseTickets(PurchaseTicketsCommand command) {
		TicketPurchaseId ticketPurchaseId = TicketPurchaseId.generate();
		CorrelationContext.replaceWith(ticketPurchaseId.value().toString());
		String commandParameters = "ticketPurchase=%s screening=%d seats=%s".formatted(
				ticketPurchaseId.abbreviated(),
				command.screeningId().value(),
				command.seats().toString().replace(" ", ""));
		commandExecution.execute(
				"PurchaseTickets", commandParameters, () -> sellAndStore(ticketPurchaseId, command));
		return ticketPurchaseId;
	}

	private void sellAndStore(TicketPurchaseId ticketPurchaseId, PurchaseTicketsCommand command) {
		if (!customerRepository.exists(command.customerId())) {
			throw new NotFoundException("Customer", command.customerId().value());
		}
		Screening screening = screeningRepository.findById(command.screeningId())
				.orElseThrow(() -> new NotFoundException("Screening", command.screeningId().value()));
		TicketPurchase ticketPurchase = TicketPurchase.purchaseSeats(
				ticketPurchaseId, command.customerId(), screening, command.seats(), clock.instant());
		screeningRepository.save(screening);
		ticketPurchaseRepository.save(ticketPurchase);
		domainEventPublisher.publish(ticketPurchase.releaseRegisteredEvents());
	}

}

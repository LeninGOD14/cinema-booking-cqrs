package dev.jpap.cinema_booking_cqrs.infrastructure.web.command;

import dev.jpap.cinema_booking_cqrs.application.command.CancelTicketPurchaseCommand;
import dev.jpap.cinema_booking_cqrs.application.command.CancelTicketPurchaseCommandHandler;
import dev.jpap.cinema_booking_cqrs.application.command.PurchaseTicketsCommand;
import dev.jpap.cinema_booking_cqrs.application.command.PurchaseTicketsCommandHandler;
import dev.jpap.cinema_booking_cqrs.domain.purchase.CustomerId;
import dev.jpap.cinema_booking_cqrs.domain.purchase.TicketPurchaseId;
import dev.jpap.cinema_booking_cqrs.domain.screening.ScreeningId;
import dev.jpap.cinema_booking_cqrs.domain.screening.SeatCode;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/ticket-purchases")
class TicketPurchaseCommandController {

	private final PurchaseTicketsCommandHandler purchaseTicketsCommandHandler;
	private final CancelTicketPurchaseCommandHandler cancelTicketPurchaseCommandHandler;

	TicketPurchaseCommandController(
			PurchaseTicketsCommandHandler purchaseTicketsCommandHandler,
			CancelTicketPurchaseCommandHandler cancelTicketPurchaseCommandHandler) {
		this.purchaseTicketsCommandHandler = purchaseTicketsCommandHandler;
		this.cancelTicketPurchaseCommandHandler = cancelTicketPurchaseCommandHandler;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	PurchaseTicketsResponse purchaseTickets(@Valid @RequestBody PurchaseTicketsRequest request) {
		TicketPurchaseId ticketPurchaseId = purchaseTicketsCommandHandler.purchaseTickets(new PurchaseTicketsCommand(
				new ScreeningId(request.screeningId()),
				new CustomerId(request.customerId()),
				request.seatCodes().stream().map(SeatCode::parse).toList()));
		return new PurchaseTicketsResponse(ticketPurchaseId.value());
	}

	@DeleteMapping("/{ticketPurchaseId}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	void cancelTicketPurchase(@PathVariable UUID ticketPurchaseId) {
		cancelTicketPurchaseCommandHandler.cancelTicketPurchase(
				new CancelTicketPurchaseCommand(new TicketPurchaseId(ticketPurchaseId)));
	}

}

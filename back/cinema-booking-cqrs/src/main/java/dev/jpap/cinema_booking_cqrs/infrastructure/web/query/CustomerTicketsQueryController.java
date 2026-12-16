package dev.jpap.cinema_booking_cqrs.infrastructure.web.query;

import dev.jpap.cinema_booking_cqrs.application.query.CustomerTicketView;
import dev.jpap.cinema_booking_cqrs.application.query.CustomerTicketsQueryPort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
class CustomerTicketsQueryController {

	private final CustomerTicketsQueryPort customerTicketsQueryPort;

	CustomerTicketsQueryController(CustomerTicketsQueryPort customerTicketsQueryPort) {
		this.customerTicketsQueryPort = customerTicketsQueryPort;
	}

	@GetMapping("/api/customers/{customerId}/tickets")
	List<CustomerTicketView> findCustomerTickets(@PathVariable long customerId) {
		return customerTicketsQueryPort.findCustomerTickets(customerId);
	}

}

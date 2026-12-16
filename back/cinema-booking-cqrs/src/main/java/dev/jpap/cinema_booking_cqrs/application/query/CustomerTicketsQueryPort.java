package dev.jpap.cinema_booking_cqrs.application.query;

import java.util.List;

public interface CustomerTicketsQueryPort {

	List<CustomerTicketView> findCustomerTickets(long customerId);

}

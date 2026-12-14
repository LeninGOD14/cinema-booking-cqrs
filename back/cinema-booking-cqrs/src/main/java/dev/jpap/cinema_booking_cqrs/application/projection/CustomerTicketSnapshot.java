package dev.jpap.cinema_booking_cqrs.application.projection;

import dev.jpap.cinema_booking_cqrs.application.query.CustomerTicketView;

public record CustomerTicketSnapshot(long customerId, long movieId, CustomerTicketView ticket) {
}

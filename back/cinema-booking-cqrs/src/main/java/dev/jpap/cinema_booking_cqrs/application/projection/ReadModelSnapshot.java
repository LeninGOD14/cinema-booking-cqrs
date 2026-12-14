package dev.jpap.cinema_booking_cqrs.application.projection;

import dev.jpap.cinema_booking_cqrs.application.query.CityView;

import java.util.List;

public record ReadModelSnapshot(
		List<CityView> cities,
		List<ScreeningSnapshot> screenings,
		List<CustomerTicketSnapshot> customerTickets) {
}

package dev.jpap.cinema_booking_cqrs.application.projection;

import dev.jpap.cinema_booking_cqrs.domain.shared.DomainEvent;

public interface ReadModelProjector {

	boolean isInterestedIn(DomainEvent event);

	void project(DomainEvent event);

}

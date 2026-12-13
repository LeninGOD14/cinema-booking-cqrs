package dev.jpap.cinema_booking_cqrs.domain.port;

import dev.jpap.cinema_booking_cqrs.domain.shared.DomainEvent;

import java.util.List;

public interface DomainEventPublisher {

	void publish(List<DomainEvent> events);

}

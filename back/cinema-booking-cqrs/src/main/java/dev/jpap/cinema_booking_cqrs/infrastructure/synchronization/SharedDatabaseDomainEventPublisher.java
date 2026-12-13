package dev.jpap.cinema_booking_cqrs.infrastructure.synchronization;

import dev.jpap.cinema_booking_cqrs.domain.port.DomainEventPublisher;
import dev.jpap.cinema_booking_cqrs.domain.shared.DomainEvent;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
class SharedDatabaseDomainEventPublisher implements DomainEventPublisher {

	@Override
	public void publish(List<DomainEvent> events) {
	}

}

package dev.jpap.cinema_booking_cqrs.domain.shared;

import java.util.ArrayList;
import java.util.List;

public abstract class AggregateRoot {

	private final List<DomainEvent> registeredEvents = new ArrayList<>();

	protected void registerEvent(DomainEvent event) {
		registeredEvents.add(event);
	}

	public List<DomainEvent> releaseRegisteredEvents() {
		List<DomainEvent> releasedEvents = List.copyOf(registeredEvents);
		registeredEvents.clear();
		return releasedEvents;
	}

}

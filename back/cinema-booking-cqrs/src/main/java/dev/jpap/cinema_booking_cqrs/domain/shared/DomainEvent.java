package dev.jpap.cinema_booking_cqrs.domain.shared;

import java.time.Instant;
import java.util.UUID;

public interface DomainEvent {

	UUID eventId();

	Instant occurredAt();

	String aggregateId();

}

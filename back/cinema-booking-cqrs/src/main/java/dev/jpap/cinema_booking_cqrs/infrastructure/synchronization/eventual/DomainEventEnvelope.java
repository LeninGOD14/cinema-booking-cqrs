package dev.jpap.cinema_booking_cqrs.infrastructure.synchronization.eventual;

import tools.jackson.databind.JsonNode;

import java.time.Instant;
import java.util.UUID;

record DomainEventEnvelope(
		UUID eventId,
		String eventType,
		Instant occurredAt,
		String aggregateId,
		String correlationId,
		JsonNode payload) {
}

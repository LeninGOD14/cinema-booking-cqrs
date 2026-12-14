package dev.jpap.cinema_booking_cqrs.application.query;

import java.time.Instant;

public record SynchronizationLagView(
		String eventType,
		String synchronizationMode,
		String aggregateId,
		Instant occurredAt,
		long lagMilliseconds) {
}

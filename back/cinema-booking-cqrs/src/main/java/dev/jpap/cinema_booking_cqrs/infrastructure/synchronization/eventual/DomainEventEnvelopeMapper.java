package dev.jpap.cinema_booking_cqrs.infrastructure.synchronization.eventual;

import dev.jpap.cinema_booking_cqrs.domain.event.ScreeningScheduled;
import dev.jpap.cinema_booking_cqrs.domain.event.TicketPurchaseCancelled;
import dev.jpap.cinema_booking_cqrs.domain.event.TicketsPurchased;
import dev.jpap.cinema_booking_cqrs.domain.screening.ScreeningId;
import dev.jpap.cinema_booking_cqrs.domain.shared.DomainEvent;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Component
@ConditionalOnProperty(name = "cinema.synchronization.mode", havingValue = "EVENTUAL")
class DomainEventEnvelopeMapper {

	private static final Map<String, Class<? extends DomainEvent>> EVENT_CLASSES_BY_TYPE = Stream
			.of(ScreeningScheduled.class, TicketsPurchased.class, TicketPurchaseCancelled.class)
			.collect(Collectors.toMap(Class::getSimpleName, eventClass -> eventClass));

	private final JsonMapper jsonMapper;

	DomainEventEnvelopeMapper(JsonMapper jsonMapper) {
		this.jsonMapper = jsonMapper;
	}

	String toJson(DomainEvent event, String correlationId) {
		return jsonMapper.writeValueAsString(new DomainEventEnvelope(
				event.eventId(),
				event.getClass().getSimpleName(),
				event.occurredAt(),
				event.aggregateId(),
				correlationId,
				jsonMapper.valueToTree(event)));
	}

	DomainEvent toDomainEvent(String envelopeJson) {
		DomainEventEnvelope envelope = jsonMapper.readValue(envelopeJson, DomainEventEnvelope.class);
		Class<? extends DomainEvent> eventClass = EVENT_CLASSES_BY_TYPE.get(envelope.eventType());
		if (eventClass == null) {
			throw new IllegalArgumentException("Unknown event type " + envelope.eventType());
		}
		return jsonMapper.treeToValue(envelope.payload(), eventClass);
	}

	static ScreeningId findScreeningId(DomainEvent event) {
		return switch (event) {
			case ScreeningScheduled scheduled -> scheduled.screeningId();
			case TicketsPurchased purchased -> purchased.screeningId();
			case TicketPurchaseCancelled cancelled -> cancelled.screeningId();
			default -> throw new IllegalArgumentException("Unsupported event " + event.getClass().getSimpleName());
		};
	}

}

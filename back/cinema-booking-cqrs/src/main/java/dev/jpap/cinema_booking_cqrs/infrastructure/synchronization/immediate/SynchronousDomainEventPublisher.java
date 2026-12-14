package dev.jpap.cinema_booking_cqrs.infrastructure.synchronization.immediate;

import dev.jpap.cinema_booking_cqrs.application.projection.ProjectionDispatcher;
import dev.jpap.cinema_booking_cqrs.application.projection.SynchronizationMode;
import dev.jpap.cinema_booking_cqrs.domain.port.DomainEventPublisher;
import dev.jpap.cinema_booking_cqrs.domain.shared.DomainEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.List;

@Component
@ConditionalOnProperty(name = "cinema.synchronization.mode", havingValue = "IMMEDIATE")
class SynchronousDomainEventPublisher implements DomainEventPublisher {

	private static final Logger SYNCHRONIZATION_LOGGER = LoggerFactory.getLogger("cinema.SYNC");

	private final ProjectionDispatcher projectionDispatcher;

	SynchronousDomainEventPublisher(ProjectionDispatcher projectionDispatcher) {
		this.projectionDispatcher = projectionDispatcher;
	}

	@Override
	public void publish(List<DomainEvent> events) {
		TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {

			@Override
			public void afterCommit() {
				events.forEach(SynchronousDomainEventPublisher.this::dispatchWithoutFailingTheCommand);
			}

		});
	}

	private void dispatchWithoutFailingTheCommand(DomainEvent event) {
		try {
			projectionDispatcher.dispatch(event, SynchronizationMode.IMMEDIATE);
		} catch (RuntimeException exception) {
			SYNCHRONIZATION_LOGGER.error(
					"{} {} aggregate={} not projected cause={} action=\"POST /api/administration/read-models/rebuild\"",
					SynchronizationMode.IMMEDIATE,
					event.getClass().getSimpleName(),
					event.aggregateId(),
					exception.getClass().getSimpleName());
		}
	}

}

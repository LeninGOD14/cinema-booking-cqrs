package dev.jpap.cinema_booking_cqrs.application.projection;

import dev.jpap.cinema_booking_cqrs.domain.shared.DomainEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Component
public class ProjectionDispatcher {

	private static final Logger SYNCHRONIZATION_LOGGER = LoggerFactory.getLogger("cinema.SYNC");

	private final List<ReadModelProjector> projectors;
	private final ReadModelUpdateLock readModelUpdateLock;
	private final Clock clock;

	public ProjectionDispatcher(
			List<ReadModelProjector> projectors, ReadModelUpdateLock readModelUpdateLock, Clock clock) {
		this.projectors = projectors;
		this.readModelUpdateLock = readModelUpdateLock;
		this.clock = clock;
	}

	public void dispatch(DomainEvent event, SynchronizationMode synchronizationMode) {
		long startedAtNanoseconds = System.nanoTime();
		List<ReadModelProjector> interestedProjectors =
				projectors.stream().filter(projector -> projector.isInterestedIn(event)).toList();
		readModelUpdateLock.runProjection(
				() -> interestedProjectors.forEach(projector -> projector.project(event)));
		SYNCHRONIZATION_LOGGER.info("{} {} projectors={} redis={}ms lag={}ms",
				synchronizationMode,
				event.getClass().getSimpleName(),
				interestedProjectors.size(),
				TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startedAtNanoseconds),
				Duration.between(event.occurredAt(), clock.instant()).toMillis());
	}

}

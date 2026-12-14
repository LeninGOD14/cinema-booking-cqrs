package dev.jpap.cinema_booking_cqrs.infrastructure.logging;

import dev.jpap.cinema_booking_cqrs.application.projection.SynchronizationMode;
import dev.jpap.cinema_booking_cqrs.infrastructure.configuration.CinemaProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
class StartupSummaryLogger {

	private static final Logger LOGGER = LoggerFactory.getLogger(StartupSummaryLogger.class);

	private final CinemaProperties cinemaProperties;

	StartupSummaryLogger(CinemaProperties cinemaProperties) {
		this.cinemaProperties = cinemaProperties;
	}

	@EventListener(ApplicationReadyEvent.class)
	void logStartupSummary() {
		LOGGER.info("CineCentral ready writeModel=postgres readModel=redis synchronization={} timeZone={}",
				SynchronizationMode.IMMEDIATE, cinemaProperties.timeZone());
	}

}

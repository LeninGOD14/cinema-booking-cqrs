package dev.jpap.cinema_booking_cqrs.infrastructure.synchronization.ondemand;

import dev.jpap.cinema_booking_cqrs.application.projection.ReadModelRebuilder;
import dev.jpap.cinema_booking_cqrs.infrastructure.configuration.SynchronizationProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Component;

@Component
class ReadModelRebuildOnStartup implements ApplicationRunner {

	private static final Logger JOB_LOGGER = LoggerFactory.getLogger("cinema.JOB");

	private final ReadModelRebuilder readModelRebuilder;
	private final SynchronizationProperties synchronizationProperties;

	ReadModelRebuildOnStartup(
			ReadModelRebuilder readModelRebuilder, SynchronizationProperties synchronizationProperties) {
		this.readModelRebuilder = readModelRebuilder;
		this.synchronizationProperties = synchronizationProperties;
	}

	@Override
	public void run(ApplicationArguments arguments) {
		if (!synchronizationProperties.rebuildOnStartupWhenEmpty()) {
			return;
		}
		try {
			if (readModelRebuilder.isReadModelOutdated()) {
				readModelRebuilder.rebuild();
			}
		} catch (DataAccessException exception) {
			JOB_LOGGER.error("ReadModelRebuild failed on startup cause={}", exception.getClass().getSimpleName());
		}
	}

}

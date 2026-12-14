package dev.jpap.cinema_booking_cqrs.infrastructure.web.administration;

import dev.jpap.cinema_booking_cqrs.application.projection.ReadModelRebuildSummary;
import dev.jpap.cinema_booking_cqrs.application.projection.ReadModelRebuilder;
import dev.jpap.cinema_booking_cqrs.application.query.SynchronizationLagsQueryPort;
import dev.jpap.cinema_booking_cqrs.infrastructure.configuration.SynchronizationProperties;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/administration")
class SynchronizationAdministrationController {

	private final ReadModelRebuilder readModelRebuilder;
	private final SynchronizationLagsQueryPort synchronizationLagsQueryPort;
	private final SynchronizationProperties synchronizationProperties;

	SynchronizationAdministrationController(
			ReadModelRebuilder readModelRebuilder,
			SynchronizationLagsQueryPort synchronizationLagsQueryPort,
			SynchronizationProperties synchronizationProperties) {
		this.readModelRebuilder = readModelRebuilder;
		this.synchronizationLagsQueryPort = synchronizationLagsQueryPort;
		this.synchronizationProperties = synchronizationProperties;
	}

	@GetMapping("/synchronization/status")
	SynchronizationStatusResponse findSynchronizationStatus() {
		return new SynchronizationStatusResponse(
				synchronizationProperties.mode(),
				synchronizationProperties.eventual().artificialDelay().toMillis(),
				synchronizationProperties.boxOfficeReport().cron(),
				synchronizationLagsQueryPort.findRecentLags());
	}

	@PostMapping("/read-models/rebuild")
	ReadModelRebuildSummary rebuildReadModels() {
		return readModelRebuilder.rebuild();
	}

}

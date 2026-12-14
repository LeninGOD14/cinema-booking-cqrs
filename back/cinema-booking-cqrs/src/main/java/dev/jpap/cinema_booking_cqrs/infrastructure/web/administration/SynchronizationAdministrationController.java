package dev.jpap.cinema_booking_cqrs.infrastructure.web.administration;

import dev.jpap.cinema_booking_cqrs.application.projection.ReadModelRebuildSummary;
import dev.jpap.cinema_booking_cqrs.application.projection.ReadModelRebuilder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/administration")
class SynchronizationAdministrationController {

	private final ReadModelRebuilder readModelRebuilder;

	SynchronizationAdministrationController(ReadModelRebuilder readModelRebuilder) {
		this.readModelRebuilder = readModelRebuilder;
	}

	@PostMapping("/read-models/rebuild")
	ReadModelRebuildSummary rebuildReadModels() {
		return readModelRebuilder.rebuild();
	}

}

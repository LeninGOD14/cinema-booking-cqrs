package dev.jpap.cinema_booking_cqrs.infrastructure.web.administration;

import dev.jpap.cinema_booking_cqrs.application.diagnostics.ScreeningConsistencyDiagnostic;
import dev.jpap.cinema_booking_cqrs.application.diagnostics.ScreeningConsistencyView;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
class DiagnosticsController {

	private final ScreeningConsistencyDiagnostic screeningConsistencyDiagnostic;

	DiagnosticsController(ScreeningConsistencyDiagnostic screeningConsistencyDiagnostic) {
		this.screeningConsistencyDiagnostic = screeningConsistencyDiagnostic;
	}

	@GetMapping("/api/administration/diagnostics/screenings/{screeningId}/consistency")
	ResponseEntity<ScreeningConsistencyView> compareTakenSeats(@PathVariable long screeningId) {
		return ResponseEntity.of(screeningConsistencyDiagnostic.compareTakenSeats(screeningId));
	}

}

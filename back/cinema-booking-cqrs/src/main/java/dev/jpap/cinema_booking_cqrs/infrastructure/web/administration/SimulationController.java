package dev.jpap.cinema_booking_cqrs.infrastructure.web.administration;

import dev.jpap.cinema_booking_cqrs.application.diagnostics.ConcurrentPurchaseSimulation;
import dev.jpap.cinema_booking_cqrs.application.diagnostics.ConcurrentPurchaseSummary;
import dev.jpap.cinema_booking_cqrs.domain.screening.ScreeningId;
import dev.jpap.cinema_booking_cqrs.domain.screening.SeatCode;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
class SimulationController {

	private final ConcurrentPurchaseSimulation concurrentPurchaseSimulation;

	SimulationController(ConcurrentPurchaseSimulation concurrentPurchaseSimulation) {
		this.concurrentPurchaseSimulation = concurrentPurchaseSimulation;
	}

	@PostMapping("/api/administration/simulations/concurrent-purchases")
	ConcurrentPurchaseSummary purchaseConcurrently(@Valid @RequestBody ConcurrentPurchasesRequest request) {
		return concurrentPurchaseSimulation.purchaseConcurrently(
				new ScreeningId(request.screeningId()),
				request.seatCodes().stream().map(SeatCode::parse).toList(),
				request.concurrentAttempts());
	}

}

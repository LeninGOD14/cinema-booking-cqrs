package dev.jpap.cinema_booking_cqrs.infrastructure.web.query;

import dev.jpap.cinema_booking_cqrs.application.query.SeatMapQueryPort;
import dev.jpap.cinema_booking_cqrs.application.query.SeatMapView;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
class SeatMapQueryController {

	private final SeatMapQueryPort seatMapQueryPort;

	SeatMapQueryController(SeatMapQueryPort seatMapQueryPort) {
		this.seatMapQueryPort = seatMapQueryPort;
	}

	@GetMapping("/api/screenings/{screeningId}/seat-map")
	ResponseEntity<SeatMapView> findSeatMap(@PathVariable long screeningId) {
		return ResponseEntity.of(seatMapQueryPort.findSeatMap(screeningId));
	}

}

package dev.jpap.cinema_booking_cqrs.infrastructure.web.query;

import dev.jpap.cinema_booking_cqrs.application.query.CinemaComplexesQueryPort;
import dev.jpap.cinema_booking_cqrs.application.query.CityView;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
class CinemaComplexesQueryController {

	private final CinemaComplexesQueryPort cinemaComplexesQueryPort;

	CinemaComplexesQueryController(CinemaComplexesQueryPort cinemaComplexesQueryPort) {
		this.cinemaComplexesQueryPort = cinemaComplexesQueryPort;
	}

	@GetMapping("/api/cinema-complexes")
	List<CityView> findCitiesWithCinemaComplexes() {
		return cinemaComplexesQueryPort.findCitiesWithCinemaComplexes();
	}

}

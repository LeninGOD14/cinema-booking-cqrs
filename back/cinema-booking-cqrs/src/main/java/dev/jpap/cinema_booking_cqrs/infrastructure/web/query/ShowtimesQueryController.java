package dev.jpap.cinema_booking_cqrs.infrastructure.web.query;

import dev.jpap.cinema_booking_cqrs.application.query.ShowtimesQueryPort;
import dev.jpap.cinema_booking_cqrs.application.query.ShowtimesView;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
class ShowtimesQueryController {

	private final ShowtimesQueryPort showtimesQueryPort;

	ShowtimesQueryController(ShowtimesQueryPort showtimesQueryPort) {
		this.showtimesQueryPort = showtimesQueryPort;
	}

	@GetMapping("/api/cinema-complexes/{cinemaComplexId}/showtimes")
	ShowtimesView findShowtimes(@PathVariable long cinemaComplexId, @RequestParam LocalDate date) {
		return showtimesQueryPort.findShowtimes(cinemaComplexId, date);
	}

}

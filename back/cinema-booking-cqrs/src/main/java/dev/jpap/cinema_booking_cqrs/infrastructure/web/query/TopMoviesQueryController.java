package dev.jpap.cinema_booking_cqrs.infrastructure.web.query;

import dev.jpap.cinema_booking_cqrs.application.query.TopMovieView;
import dev.jpap.cinema_booking_cqrs.application.query.TopMoviesQueryPort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
class TopMoviesQueryController {

	private final TopMoviesQueryPort topMoviesQueryPort;

	TopMoviesQueryController(TopMoviesQueryPort topMoviesQueryPort) {
		this.topMoviesQueryPort = topMoviesQueryPort;
	}

	@GetMapping("/api/top-movies")
	List<TopMovieView> findTopMovies(@RequestParam LocalDate date) {
		return topMoviesQueryPort.findTopMovies(date);
	}

}

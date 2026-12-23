package dev.jpap.cinema_booking_cqrs.infrastructure.readmodel;

import dev.jpap.cinema_booking_cqrs.application.query.MovieShowtimesView;
import dev.jpap.cinema_booking_cqrs.application.query.ScreeningShowtimeView;
import dev.jpap.cinema_booking_cqrs.application.query.ShowtimesQueryPort;
import dev.jpap.cinema_booking_cqrs.application.query.ShowtimesView;
import dev.jpap.cinema_booking_cqrs.infrastructure.logging.QueryExecutionLogger;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDate;
import java.util.List;

@Repository
class ShowtimesRedisAdapter implements ShowtimesQueryPort {

	private final StringRedisTemplate stringRedisTemplate;
	private final JsonMapper jsonMapper;
	private final QueryExecutionLogger queryExecutionLogger;

	ShowtimesRedisAdapter(
			StringRedisTemplate stringRedisTemplate,
			JsonMapper jsonMapper,
			QueryExecutionLogger queryExecutionLogger) {
		this.stringRedisTemplate = stringRedisTemplate;
		this.jsonMapper = jsonMapper;
		this.queryExecutionLogger = queryExecutionLogger;
	}

	@Override
	public ShowtimesView findShowtimes(long cinemaComplexId, LocalDate date) {
		return queryExecutionLogger.measure(
				"Showtimes cinemaComplex=%d date=%s".formatted(cinemaComplexId, date),
				"redis",
				() -> readShowtimes(cinemaComplexId, date));
	}

	private ShowtimesView readShowtimes(long cinemaComplexId, LocalDate date) {
		String showtimesJson =
				stringRedisTemplate.opsForValue().get(ReadModelKeys.showtimes(cinemaComplexId, date));
		if (showtimesJson == null) {
			return new ShowtimesView(cinemaComplexId, date, List.of());
		}
		ShowtimesView showtimes = jsonMapper.readValue(showtimesJson, ShowtimesView.class);
		return new ShowtimesView(
				showtimes.cinemaComplexId(),
				showtimes.date(),
				showtimes.movies().stream().map(this::withCurrentRatingAndAvailability).toList());
	}

	private MovieShowtimesView withCurrentRatingAndAvailability(MovieShowtimesView movie) {
		MovieRatingSummary ratingSummary = MovieRatingSummary.fromFields(stringRedisTemplate
				.<String, String>opsForHash()
				.entries(ReadModelKeys.movieRatingSummary(movie.movieId())));
		return new MovieShowtimesView(
				movie.movieId(),
				movie.title(),
				movie.durationInMinutes(),
				movie.ageRating(),
				ratingSummary.averageStars(),
				ratingSummary.ratingCount(),
				movie.screenings().stream().map(this::withCurrentAvailability).toList());
	}

	private ScreeningShowtimeView withCurrentAvailability(ScreeningShowtimeView screening) {
		long takenSeatCount = stringRedisTemplate.opsForSet().size(ReadModelKeys.takenSeats(screening.screeningId()));
		return new ScreeningShowtimeView(
				screening.screeningId(),
				screening.auditoriumName(),
				screening.screeningFormat(),
				screening.startsAt(),
				screening.seatPrice(),
				Math.toIntExact(screening.totalSeats() - takenSeatCount),
				screening.totalSeats());
	}

}

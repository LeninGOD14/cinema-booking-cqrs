package dev.jpap.cinema_booking_cqrs.infrastructure.readmodel;

import dev.jpap.cinema_booking_cqrs.application.query.TopMovieView;
import dev.jpap.cinema_booking_cqrs.application.query.TopMoviesQueryPort;
import dev.jpap.cinema_booking_cqrs.infrastructure.logging.QueryExecutionLogger;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Repository
class TopMoviesRedisAdapter implements TopMoviesQueryPort {

	private static final int MAXIMUM_MOVIE_COUNT = 10;

	private final StringRedisTemplate stringRedisTemplate;
	private final QueryExecutionLogger queryExecutionLogger;

	TopMoviesRedisAdapter(StringRedisTemplate stringRedisTemplate, QueryExecutionLogger queryExecutionLogger) {
		this.stringRedisTemplate = stringRedisTemplate;
		this.queryExecutionLogger = queryExecutionLogger;
	}

	@Override
	public List<TopMovieView> findTopMovies(LocalDate date) {
		return queryExecutionLogger.measure("TopMovies date=" + date, "redis", () -> readTopMovies(date));
	}

	private List<TopMovieView> readTopMovies(LocalDate date) {
		Map<String, String> titlesByMovieId =
				stringRedisTemplate.<String, String>opsForHash().entries(ReadModelKeys.MOVIE_TITLES);
		return stringRedisTemplate.opsForZSet()
				.reverseRangeWithScores(ReadModelKeys.topMovies(date), 0, MAXIMUM_MOVIE_COUNT - 1L).stream()
				.map(rankedMovie -> new TopMovieView(
						Long.parseLong(rankedMovie.getValue()),
						titlesByMovieId.get(rankedMovie.getValue()),
						rankedMovie.getScore().intValue()))
				.toList();
	}

}

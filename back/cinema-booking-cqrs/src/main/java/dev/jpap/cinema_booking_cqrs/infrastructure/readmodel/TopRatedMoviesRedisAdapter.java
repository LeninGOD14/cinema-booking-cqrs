package dev.jpap.cinema_booking_cqrs.infrastructure.readmodel;

import dev.jpap.cinema_booking_cqrs.application.query.TopRatedMoviesQueryPort;
import dev.jpap.cinema_booking_cqrs.application.query.TopRatedMovieView;
import dev.jpap.cinema_booking_cqrs.infrastructure.logging.QueryExecutionLogger;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

@Repository
class TopRatedMoviesRedisAdapter implements TopRatedMoviesQueryPort {

	private static final int AVERAGE_DECIMALS = 2;
	private static final Comparator<TopRatedMovieView> BEST_RATED_FIRST = Comparator
			.comparing(TopRatedMovieView::averageStars)
			.thenComparing(TopRatedMovieView::ratingCount)
			.reversed()
			.thenComparing(TopRatedMovieView::title);

	private final StringRedisTemplate stringRedisTemplate;
	private final QueryExecutionLogger queryExecutionLogger;

	TopRatedMoviesRedisAdapter(StringRedisTemplate stringRedisTemplate, QueryExecutionLogger queryExecutionLogger) {
		this.stringRedisTemplate = stringRedisTemplate;
		this.queryExecutionLogger = queryExecutionLogger;
	}

	@Override
	public List<TopRatedMovieView> findTopRatedMovies() {
		return queryExecutionLogger.measure("TopRatedMovies", "redis", this::readTopRatedMovies);
	}

	private List<TopRatedMovieView> readTopRatedMovies() {
		Map<String, String> titles =
				stringRedisTemplate.<String, String>opsForHash().entries(ReadModelKeys.MOVIE_TITLES);
		Map<String, String> ratingCounts = stringRedisTemplate.<String, String>opsForHash()
				.entries(ReadModelKeys.TOP_RATED_MOVIES_RATING_COUNTS);
		return stringRedisTemplate.opsForZSet()
				.reverseRangeWithScores(ReadModelKeys.TOP_RATED_MOVIES, 0, -1).stream()
				.map(rankedMovie -> new TopRatedMovieView(
						Long.parseLong(rankedMovie.getValue()),
						titles.getOrDefault(rankedMovie.getValue(), ""),
						BigDecimal.valueOf(rankedMovie.getScore()).setScale(AVERAGE_DECIMALS, RoundingMode.HALF_UP),
						Integer.parseInt(ratingCounts.getOrDefault(rankedMovie.getValue(), "0"))))
				.sorted(BEST_RATED_FIRST)
				.toList();
	}
}

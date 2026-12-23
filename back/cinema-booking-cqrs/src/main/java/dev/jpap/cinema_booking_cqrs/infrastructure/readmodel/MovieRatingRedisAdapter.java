package dev.jpap.cinema_booking_cqrs.infrastructure.readmodel;

import dev.jpap.cinema_booking_cqrs.application.query.CustomerRatingView;
import dev.jpap.cinema_booking_cqrs.application.query.MovieRatingQueryPort;
import dev.jpap.cinema_booking_cqrs.application.query.MovieRatingView;
import dev.jpap.cinema_booking_cqrs.infrastructure.logging.QueryExecutionLogger;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.json.JsonMapper;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Repository
class MovieRatingRedisAdapter implements MovieRatingQueryPort {

	private final StringRedisTemplate stringRedisTemplate;
	private final JsonMapper jsonMapper;
	private final QueryExecutionLogger queryExecutionLogger;

	MovieRatingRedisAdapter(
			StringRedisTemplate stringRedisTemplate,
			JsonMapper jsonMapper,
			QueryExecutionLogger queryExecutionLogger) {
		this.stringRedisTemplate = stringRedisTemplate;
		this.jsonMapper = jsonMapper;
		this.queryExecutionLogger = queryExecutionLogger;
	}

	@Override
	public Optional<MovieRatingView> findMovieRating(long movieId) {
		return queryExecutionLogger.measure("MovieRating movie=" + movieId, "redis", () -> readMovieRating(movieId));
	}

	private Optional<MovieRatingView> readMovieRating(long movieId) {
		String title = stringRedisTemplate.<String, String>opsForHash()
				.get(ReadModelKeys.MOVIE_TITLES, Long.toString(movieId));
		return Optional.ofNullable(title).map(movieTitle -> {
			MovieRatingSummary summary = MovieRatingSummary.fromFields(stringRedisTemplate.<String, String>opsForHash()
					.entries(ReadModelKeys.movieRatingSummary(movieId)));
			return new MovieRatingView(
					movieId, movieTitle, summary.averageStars(), summary.ratingCount(), readCustomerRatings(movieId));
		});
	}

	private List<CustomerRatingView> readCustomerRatings(long movieId) {
		return stringRedisTemplate.<String, String>opsForHash()
				.values(ReadModelKeys.customerRatings(movieId)).stream()
				.map(ratingJson -> jsonMapper.readValue(ratingJson, CustomerRatingEntry.class).toView())
				.sorted(Comparator.comparing(CustomerRatingView::customerId))
				.toList();
	}
}

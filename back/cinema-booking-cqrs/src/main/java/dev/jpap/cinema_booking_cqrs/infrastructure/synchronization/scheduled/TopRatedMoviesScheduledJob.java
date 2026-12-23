package dev.jpap.cinema_booking_cqrs.infrastructure.synchronization.scheduled;

import dev.jpap.cinema_booking_cqrs.infrastructure.readmodel.ReadModelKeys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.RedisOperations;
import org.springframework.data.redis.core.SessionCallback;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Component
public class TopRatedMoviesScheduledJob {

	private static final Logger JOB_LOGGER = LoggerFactory.getLogger("cinema.JOB");
	private static final String AVERAGE_STARS_BY_MOVIE = """
			select movie_id,
			       round(avg(stars), 2) as average_stars,
			       count(*) as rating_count
			from movie_rating
			group by movie_id
			order by average_stars desc, rating_count desc
			""";

	private final JdbcClient jdbcClient;
	private final StringRedisTemplate stringRedisTemplate;

	TopRatedMoviesScheduledJob(JdbcClient jdbcClient, StringRedisTemplate stringRedisTemplate) {
		this.jdbcClient = jdbcClient;
		this.stringRedisTemplate = stringRedisTemplate;
	}

	@Scheduled(cron = "${cinema.synchronization.top-rated-movies.cron}")
	void updateRankingOnSchedule() {
		try {
			updateRanking();
		} catch (DataAccessException exception) {
			JOB_LOGGER.error("TopRatedMovies failed cause={}", exception.getClass().getSimpleName());
		}
	}

	public void updateRanking() {
		long startedAtNanoseconds = System.nanoTime();
		List<RankedMovie> rankedMovies = jdbcClient.sql(AVERAGE_STARS_BY_MOVIE)
				.query((resultSet, rowNumber) -> new RankedMovie(
						resultSet.getString("movie_id"),
						resultSet.getDouble("average_stars"),
						resultSet.getInt("rating_count")))
				.list();
		replaceRankingAtomically(rankedMovies);
		JOB_LOGGER.info("TopRatedMovies movies={} ratings={} ranking={} total={}ms",
				rankedMovies.size(),
				rankedMovies.stream().mapToInt(RankedMovie::ratingCount).sum(),
				rankedMovies.stream().map(RankedMovie::toString).toList().toString().replace(" ", ""),
				TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startedAtNanoseconds));
	}

	private void replaceRankingAtomically(List<RankedMovie> rankedMovies) {
		stringRedisTemplate.execute(new SessionCallback<List<Object>>() {
			@Override
			@SuppressWarnings("unchecked")
			public <Key, Value> List<Object> execute(RedisOperations<Key, Value> operations) {
				RedisOperations<String, String> ranking = (RedisOperations<String, String>) operations;
				ranking.multi();
				ranking.delete(List.of(
						ReadModelKeys.TOP_RATED_MOVIES, ReadModelKeys.TOP_RATED_MOVIES_RATING_COUNTS));
				rankedMovies.forEach(rankedMovie -> {
					ranking.opsForZSet().add(
							ReadModelKeys.TOP_RATED_MOVIES, rankedMovie.movieId(), rankedMovie.averageStars());
					ranking.opsForHash().put(
							ReadModelKeys.TOP_RATED_MOVIES_RATING_COUNTS,
							rankedMovie.movieId(),
							Integer.toString(rankedMovie.ratingCount()));
				});
				return ranking.exec();
			}
		});
	}

	private record RankedMovie(String movieId, double averageStars, int ratingCount) {

		@Override
		public String toString() {
			return movieId + ":" + averageStars;
		}
	}
}

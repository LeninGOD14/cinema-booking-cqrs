package dev.jpap.cinema_booking_cqrs.infrastructure.readmodel;

import dev.jpap.cinema_booking_cqrs.application.projection.ReadModelProjector;
import dev.jpap.cinema_booking_cqrs.domain.event.MovieRated;
import dev.jpap.cinema_booking_cqrs.domain.shared.DomainEvent;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;

@Component
class MovieRatingProjector implements ReadModelProjector {

	private static final RedisScript<Long> PROJECT_MOVIE_RATING =
			RedisScript.of(new ClassPathResource("redis/project-movie-rating.lua"), Long.class);

	private final StringRedisTemplate stringRedisTemplate;
	private final JsonMapper jsonMapper;

	MovieRatingProjector(StringRedisTemplate stringRedisTemplate, JsonMapper jsonMapper) {
		this.stringRedisTemplate = stringRedisTemplate;
		this.jsonMapper = jsonMapper;
	}

	@Override
	public boolean isInterestedIn(DomainEvent event) {
		return event instanceof MovieRated;
	}

	@Override
	public void project(DomainEvent event) {
		if (!(event instanceof MovieRated movieRated)) {
			throw new IllegalArgumentException("Unsupported event " + event.getClass().getSimpleName());
		}
		long movieId = movieRated.movieId().value();
		CustomerRatingEntry customerRating = CustomerRatingEntry.ratedAt(
				movieRated.occurredAt(), movieRated.customerId().value(), movieRated.stars().value());
		stringRedisTemplate.execute(
				PROJECT_MOVIE_RATING,
				List.of(
						ReadModelKeys.customerRatings(movieId),
						ReadModelKeys.movieRatingSummary(movieId),
						ReadModelKeys.TOP_RATED_MOVIES,
						ReadModelKeys.TOP_RATED_MOVIES_RATING_COUNTS),
				Long.toString(movieId),
				Long.toString(customerRating.customerId()),
				Long.toString(customerRating.ratedAtInMicroseconds()),
				jsonMapper.writeValueAsString(customerRating));
	}
}

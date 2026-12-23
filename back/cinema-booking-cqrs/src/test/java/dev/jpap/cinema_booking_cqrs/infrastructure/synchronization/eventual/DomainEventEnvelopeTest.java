package dev.jpap.cinema_booking_cqrs.infrastructure.synchronization.eventual;

import dev.jpap.cinema_booking_cqrs.domain.catalog.MovieId;
import dev.jpap.cinema_booking_cqrs.domain.event.MovieRated;
import dev.jpap.cinema_booking_cqrs.domain.purchase.CustomerId;
import dev.jpap.cinema_booking_cqrs.domain.rating.MovieRatingId;
import dev.jpap.cinema_booking_cqrs.domain.rating.StarRating;
import dev.jpap.cinema_booking_cqrs.domain.screening.ScreeningId;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class DomainEventEnvelopeTest {

	private final JsonMapper jsonMapper = JsonMapper.builder().build();
	private final MovieRated movieRated = new MovieRated(
			UUID.randomUUID(), Instant.parse("2030-05-10T22:00:00.123456Z"), MovieRatingId.generate(),
			new MovieId(3), new CustomerId(1), new ScreeningId(1000), new StarRating(5));

	@Test
	void shouldPartitionMovieRatedByMovie() {
		assertThat(DomainEventEnvelope.partitionKey(movieRated)).isEqualTo("3");
	}

	@Test
	void shouldRestoreTheSameMovieRatedEventAfterTravellingAsJson() {
		String envelopeJson =
				jsonMapper.writeValueAsString(DomainEventEnvelope.wrap(movieRated, "correlation", jsonMapper));

		DomainEventEnvelope receivedEnvelope = jsonMapper.readValue(envelopeJson, DomainEventEnvelope.class);

		assertThat(receivedEnvelope.eventType()).isEqualTo("MovieRated");
		assertThat(receivedEnvelope.unwrap(jsonMapper)).isEqualTo(movieRated);
	}
}

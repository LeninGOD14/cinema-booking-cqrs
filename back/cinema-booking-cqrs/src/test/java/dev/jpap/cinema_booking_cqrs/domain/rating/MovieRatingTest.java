package dev.jpap.cinema_booking_cqrs.domain.rating;

import dev.jpap.cinema_booking_cqrs.domain.catalog.MovieId;
import dev.jpap.cinema_booking_cqrs.domain.event.MovieRated;
import dev.jpap.cinema_booking_cqrs.domain.exception.ConfirmedPurchaseRequiredException;
import dev.jpap.cinema_booking_cqrs.domain.exception.InvalidStarRatingException;
import dev.jpap.cinema_booking_cqrs.domain.exception.ScreeningNotStartedException;
import dev.jpap.cinema_booking_cqrs.domain.purchase.CustomerId;
import dev.jpap.cinema_booking_cqrs.domain.purchase.TicketPurchase;
import dev.jpap.cinema_booking_cqrs.domain.purchase.TicketPurchaseId;
import dev.jpap.cinema_booking_cqrs.domain.screening.Screening;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static dev.jpap.cinema_booking_cqrs.domain.DomainFixtures.CURRENT_TIME;
import static dev.jpap.cinema_booking_cqrs.domain.DomainFixtures.CUSTOMER_ID;
import static dev.jpap.cinema_booking_cqrs.domain.DomainFixtures.MOVIE_ID;
import static dev.jpap.cinema_booking_cqrs.domain.DomainFixtures.SCREENING_START;
import static dev.jpap.cinema_booking_cqrs.domain.DomainFixtures.seats;
import static dev.jpap.cinema_booking_cqrs.domain.DomainFixtures.vipScreening;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

class MovieRatingTest {

	private static final Instant AFTER_SCREENING_START = SCREENING_START.plus(Duration.ofHours(2));

	private final Screening screening = vipScreening();
	private final TicketPurchase ticketPurchase = TicketPurchase.purchaseSeats(
			TicketPurchaseId.generate(), CUSTOMER_ID, screening, seats("A1"), CURRENT_TIME);

	@Test
	void shouldRateWatchedMovieAndRegisterMovieRatedEvent() {
		MovieRating movieRating = rate(5, AFTER_SCREENING_START);

		assertThat(movieRating.movieId()).isEqualTo(MOVIE_ID);
		assertThat(movieRating.stars()).isEqualTo(new StarRating(5));
		assertThat(movieRating.releaseRegisteredEvents()).singleElement()
				.isInstanceOfSatisfying(MovieRated.class, event -> {
					assertThat(event.eventId()).isNotNull();
					assertThat(event.occurredAt()).isEqualTo(AFTER_SCREENING_START);
					assertThat(event.aggregateId()).isEqualTo(movieRating.id().value().toString());
					assertThat(event.movieId()).isEqualTo(MOVIE_ID);
					assertThat(event.customerId()).isEqualTo(CUSTOMER_ID);
					assertThat(event.screeningId()).isEqualTo(screening.id());
					assertThat(event.stars()).isEqualTo(new StarRating(5));
				});
	}

	@Test
	void shouldAcceptRatingExactlyWhenScreeningStartsAndRejectItJustBefore() {
		assertThat(rate(4, SCREENING_START).stars()).isEqualTo(new StarRating(4));
		assertThatExceptionOfType(ScreeningNotStartedException.class)
				.isThrownBy(() -> rate(4, SCREENING_START.minus(1, ChronoUnit.MICROS)));
	}

	@Test
	void shouldRejectRatingWithoutPurchase() {
		assertThatExceptionOfType(ConfirmedPurchaseRequiredException.class)
				.isThrownBy(() -> MovieRating.rateWatchedMovie(
						MovieRatingId.generate(), CUSTOMER_ID, screening, List.of(), new StarRating(5),
						AFTER_SCREENING_START));
	}

	@Test
	void shouldRejectRatingWhenPurchaseWasCancelled() {
		ticketPurchase.cancel(screening, CURRENT_TIME);

		assertThatExceptionOfType(ConfirmedPurchaseRequiredException.class)
				.isThrownBy(() -> rate(5, AFTER_SCREENING_START));
	}

	@Test
	void shouldRejectRatingWhenPurchaseBelongsToAnotherCustomer() {
		assertThatExceptionOfType(ConfirmedPurchaseRequiredException.class)
				.isThrownBy(() -> MovieRating.rateWatchedMovie(
						MovieRatingId.generate(), new CustomerId(2), screening, List.of(ticketPurchase),
						new StarRating(5), AFTER_SCREENING_START));
	}

	@Test
	void shouldReplaceStarsKeepingTheSameRatingAndRegisteringAnotherEvent() {
		MovieRating movieRating = rate(2, AFTER_SCREENING_START);
		MovieRatingId originalId = movieRating.id();
		movieRating.releaseRegisteredEvents();
		Instant replacementTime = AFTER_SCREENING_START.plusSeconds(60);

		movieRating.replaceStars(screening, List.of(ticketPurchase), new StarRating(5), replacementTime);

		assertThat(movieRating.id()).isEqualTo(originalId);
		assertThat(movieRating.stars()).isEqualTo(new StarRating(5));
		assertThat(movieRating.ratedAt()).isEqualTo(replacementTime);
		assertThat(movieRating.releaseRegisteredEvents()).singleElement()
				.isInstanceOfSatisfying(MovieRated.class, event -> {
					assertThat(event.movieRatingId()).isEqualTo(originalId);
					assertThat(event.stars()).isEqualTo(new StarRating(5));
				});
	}

	@Test
	void shouldNotReplaceStarsWithScreeningOfAnotherMovie() {
		MovieRating otherMovieRating = MovieRating.restore(
				MovieRatingId.generate(), new MovieId(4), CUSTOMER_ID, screening.id(), new StarRating(3),
				AFTER_SCREENING_START);

		assertThatIllegalArgumentException().isThrownBy(() -> otherMovieRating.replaceStars(
				screening, List.of(ticketPurchase), new StarRating(1), AFTER_SCREENING_START));
		assertThat(otherMovieRating.releaseRegisteredEvents()).isEmpty();
	}

	@ParameterizedTest
	@ValueSource(ints = {-1, 0, 6})
	void shouldRejectStarsOutsideTheScale(int stars) {
		assertThatExceptionOfType(InvalidStarRatingException.class).isThrownBy(() -> new StarRating(stars));
	}

	private MovieRating rate(int stars, Instant currentTime) {
		return MovieRating.rateWatchedMovie(
				MovieRatingId.generate(), CUSTOMER_ID, screening, List.of(ticketPurchase), new StarRating(stars),
				currentTime);
	}
}

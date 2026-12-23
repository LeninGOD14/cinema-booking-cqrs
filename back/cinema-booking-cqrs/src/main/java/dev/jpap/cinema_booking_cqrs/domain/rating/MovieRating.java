package dev.jpap.cinema_booking_cqrs.domain.rating;

import dev.jpap.cinema_booking_cqrs.domain.catalog.MovieId;
import dev.jpap.cinema_booking_cqrs.domain.event.MovieRated;
import dev.jpap.cinema_booking_cqrs.domain.exception.ConfirmedPurchaseRequiredException;
import dev.jpap.cinema_booking_cqrs.domain.exception.ScreeningNotStartedException;
import dev.jpap.cinema_booking_cqrs.domain.purchase.CustomerId;
import dev.jpap.cinema_booking_cqrs.domain.purchase.TicketPurchase;
import dev.jpap.cinema_booking_cqrs.domain.screening.Screening;
import dev.jpap.cinema_booking_cqrs.domain.screening.ScreeningId;
import dev.jpap.cinema_booking_cqrs.domain.shared.AggregateRoot;

import java.time.Instant;
import java.util.Collection;
import java.util.UUID;

public class MovieRating extends AggregateRoot {

	private final MovieRatingId id;
	private final MovieId movieId;
	private final CustomerId customerId;
	private ScreeningId screeningId;
	private StarRating stars;
	private Instant ratedAt;

	private MovieRating(
			MovieRatingId id,
			MovieId movieId,
			CustomerId customerId,
			ScreeningId screeningId,
			StarRating stars,
			Instant ratedAt) {
		this.id = id;
		this.movieId = movieId;
		this.customerId = customerId;
		this.screeningId = screeningId;
		this.stars = stars;
		this.ratedAt = ratedAt;
	}

	public static MovieRating rateWatchedMovie(
			MovieRatingId id,
			CustomerId customerId,
			Screening screening,
			Collection<TicketPurchase> ticketPurchases,
			StarRating stars,
			Instant currentTime) {
		verifyMovieWasWatched(customerId, screening, ticketPurchases, currentTime);
		MovieRating movieRating =
				new MovieRating(id, screening.movieId(), customerId, screening.id(), stars, currentTime);
		movieRating.registerMovieRated();
		return movieRating;
	}

	public static MovieRating restore(
			MovieRatingId id,
			MovieId movieId,
			CustomerId customerId,
			ScreeningId screeningId,
			StarRating stars,
			Instant ratedAt) {
		return new MovieRating(id, movieId, customerId, screeningId, stars, ratedAt);
	}

	public void replaceStars(
			Screening screening,
			Collection<TicketPurchase> ticketPurchases,
			StarRating updatedStars,
			Instant currentTime) {
		if (!screening.movieId().equals(movieId)) {
			throw new IllegalArgumentException("Movie rating belongs to a different movie");
		}
		verifyMovieWasWatched(customerId, screening, ticketPurchases, currentTime);
		screeningId = screening.id();
		stars = updatedStars;
		ratedAt = currentTime;
		registerMovieRated();
	}

	private static void verifyMovieWasWatched(
			CustomerId customerId,
			Screening screening,
			Collection<TicketPurchase> ticketPurchases,
			Instant currentTime) {
		boolean hasConfirmedPurchase = ticketPurchases.stream()
				.anyMatch(ticketPurchase -> ticketPurchase.isConfirmedFor(customerId, screening.id()));
		if (!hasConfirmedPurchase) {
			throw new ConfirmedPurchaseRequiredException(customerId, screening.id());
		}
		if (!screening.hasStarted(currentTime)) {
			throw new ScreeningNotStartedException(screening.id());
		}
	}

	private void registerMovieRated() {
		registerEvent(new MovieRated(UUID.randomUUID(), ratedAt, id, movieId, customerId, screeningId, stars));
	}

	public MovieRatingId id() {
		return id;
	}

	public MovieId movieId() {
		return movieId;
	}

	public CustomerId customerId() {
		return customerId;
	}

	public ScreeningId screeningId() {
		return screeningId;
	}

	public StarRating stars() {
		return stars;
	}

	public Instant ratedAt() {
		return ratedAt;
	}
}

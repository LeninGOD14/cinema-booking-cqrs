package dev.jpap.cinema_booking_cqrs.infrastructure.persistence;

import dev.jpap.cinema_booking_cqrs.domain.catalog.MovieId;
import dev.jpap.cinema_booking_cqrs.domain.port.MovieRatingRepository;
import dev.jpap.cinema_booking_cqrs.domain.purchase.CustomerId;
import dev.jpap.cinema_booking_cqrs.domain.rating.MovieRating;
import dev.jpap.cinema_booking_cqrs.domain.rating.MovieRatingId;
import dev.jpap.cinema_booking_cqrs.domain.rating.StarRating;
import dev.jpap.cinema_booking_cqrs.domain.screening.ScreeningId;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
class MovieRatingPersistenceAdapter implements MovieRatingRepository {

	private final MovieRatingJpaRepository movieRatingJpaRepository;

	MovieRatingPersistenceAdapter(MovieRatingJpaRepository movieRatingJpaRepository) {
		this.movieRatingJpaRepository = movieRatingJpaRepository;
	}

	@Override
	public Optional<MovieRating> findByMovieAndCustomer(MovieId movieId, CustomerId customerId) {
		return movieRatingJpaRepository.findByMovieIdAndCustomerId(movieId.value(), customerId.value())
				.map(MovieRatingPersistenceAdapter::toDomain);
	}

	@Override
	public List<MovieRating> findByMovie(MovieId movieId) {
		return movieRatingJpaRepository.findByMovieId(movieId.value()).stream()
				.map(MovieRatingPersistenceAdapter::toDomain)
				.toList();
	}

	@Override
	public void save(MovieRating movieRating) {
		movieRatingJpaRepository.findById(movieRating.id().value()).ifPresentOrElse(
				storedMovieRating -> storedMovieRating.replaceStars(
						movieRating.screeningId().value(), movieRating.stars().value(), movieRating.ratedAt()),
				() -> movieRatingJpaRepository.save(toNewEntity(movieRating)));
		try {
			movieRatingJpaRepository.flush();
		} catch (DataIntegrityViolationException exception) {
			throw new OptimisticLockingFailureException("The movie was rated concurrently", exception);
		}
	}

	private static MovieRating toDomain(MovieRatingJpaEntity movieRating) {
		return MovieRating.restore(
				new MovieRatingId(movieRating.id()),
				new MovieId(movieRating.movieId()),
				new CustomerId(movieRating.customerId()),
				new ScreeningId(movieRating.screeningId()),
				new StarRating(movieRating.stars()),
				movieRating.ratedAt());
	}

	private static MovieRatingJpaEntity toNewEntity(MovieRating movieRating) {
		return new MovieRatingJpaEntity(
				movieRating.id().value(),
				movieRating.movieId().value(),
				movieRating.customerId().value(),
				movieRating.screeningId().value(),
				movieRating.stars().value(),
				movieRating.ratedAt());
	}
}

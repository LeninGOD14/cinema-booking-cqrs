package dev.jpap.cinema_booking_cqrs.application.diagnostics;

import dev.jpap.cinema_booking_cqrs.application.query.CustomerRatingView;
import dev.jpap.cinema_booking_cqrs.application.query.MovieRatingQueryPort;
import dev.jpap.cinema_booking_cqrs.application.query.MovieRatingView;
import dev.jpap.cinema_booking_cqrs.domain.catalog.MovieId;
import dev.jpap.cinema_booking_cqrs.domain.port.MovieRatingRepository;
import dev.jpap.cinema_booking_cqrs.domain.rating.MovieRating;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

@Component
public class MovieRatingConsistencyDiagnostic {

	private static final int AVERAGE_DECIMALS = 2;

	private final MovieRatingRepository movieRatingRepository;
	private final MovieRatingQueryPort movieRatingQueryPort;

	public MovieRatingConsistencyDiagnostic(
			MovieRatingRepository movieRatingRepository, MovieRatingQueryPort movieRatingQueryPort) {
		this.movieRatingRepository = movieRatingRepository;
		this.movieRatingQueryPort = movieRatingQueryPort;
	}

	public MovieRatingConsistencyView compareRatings(long movieId) {
		List<CustomerRatingView> postgresRatings = movieRatingRepository.findByMovie(new MovieId(movieId)).stream()
				.map(MovieRatingConsistencyDiagnostic::toView)
				.sorted(Comparator.comparing(CustomerRatingView::customerId))
				.toList();
		Optional<MovieRatingView> redisMovieRating = movieRatingQueryPort.findMovieRating(movieId);
		List<CustomerRatingView> redisRatings = redisMovieRating.map(MovieRatingView::ratings).orElse(List.of());
		BigDecimal postgresAverageStars = averageStars(postgresRatings);
		BigDecimal redisAverageStars =
				redisMovieRating.map(MovieRatingView::averageStars).orElse(BigDecimal.ZERO);
		List<Long> differingCustomerIds = findDifferingCustomerIds(postgresRatings, redisRatings);
		return new MovieRatingConsistencyView(
				movieId,
				differingCustomerIds.isEmpty() && postgresAverageStars.compareTo(redisAverageStars) == 0,
				postgresAverageStars,
				redisAverageStars,
				postgresRatings,
				redisRatings,
				differingCustomerIds);
	}

	private static CustomerRatingView toView(MovieRating movieRating) {
		return new CustomerRatingView(
				movieRating.customerId().value(), movieRating.stars().value(), movieRating.ratedAt());
	}

	private static BigDecimal averageStars(List<CustomerRatingView> ratings) {
		if (ratings.isEmpty()) {
			return BigDecimal.ZERO;
		}
		int totalStars = ratings.stream().mapToInt(CustomerRatingView::stars).sum();
		return BigDecimal.valueOf(totalStars)
				.divide(BigDecimal.valueOf(ratings.size()), AVERAGE_DECIMALS, RoundingMode.HALF_UP);
	}

	private static List<Long> findDifferingCustomerIds(
			List<CustomerRatingView> postgresRatings, List<CustomerRatingView> redisRatings) {
		return Stream.concat(
						postgresRatings.stream().filter(rating -> !redisRatings.contains(rating)),
						redisRatings.stream().filter(rating -> !postgresRatings.contains(rating)))
				.map(CustomerRatingView::customerId)
				.distinct()
				.sorted()
				.toList();
	}
}

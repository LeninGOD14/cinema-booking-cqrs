package dev.jpap.cinema_booking_cqrs.infrastructure.readmodel;

import dev.jpap.cinema_booking_cqrs.application.projection.ScreeningSnapshot;
import dev.jpap.cinema_booking_cqrs.application.query.MovieShowtimesView;
import dev.jpap.cinema_booking_cqrs.application.query.ScreeningShowtimeView;
import dev.jpap.cinema_booking_cqrs.application.query.ShowtimesView;

import java.util.Comparator;
import java.util.stream.Stream;

final class ShowtimesComposer {

	private static final Comparator<MovieShowtimesView> MOVIE_ORDER =
			Comparator.comparing(MovieShowtimesView::title).thenComparing(MovieShowtimesView::movieId);
	private static final Comparator<ScreeningShowtimeView> SCREENING_ORDER =
			Comparator.comparing(ScreeningShowtimeView::startsAt).thenComparing(ScreeningShowtimeView::screeningId);

	private ShowtimesComposer() {
	}

	static ShowtimesView withScreening(ShowtimesView showtimes, ScreeningSnapshot screening, int takenSeatCount) {
		Stream<ScreeningShowtimeView> otherScreeningsOfMovie = showtimes.movies().stream()
				.filter(movie -> movie.movieId() == screening.movieId())
				.flatMap(movie -> movie.screenings().stream())
				.filter(showtime -> showtime.screeningId() != screening.screeningId());
		MovieShowtimesView updatedMovie = new MovieShowtimesView(
				screening.movieId(),
				screening.movieTitle(),
				screening.durationInMinutes(),
				screening.ageRating(),
				screening.genres(),
				Stream.concat(otherScreeningsOfMovie, Stream.of(toShowtime(screening, takenSeatCount)))
						.sorted(SCREENING_ORDER)
						.toList());
		Stream<MovieShowtimesView> otherMovies =
				showtimes.movies().stream().filter(movie -> movie.movieId() != screening.movieId());
		return new ShowtimesView(
				showtimes.cinemaComplexId(),
				showtimes.date(),
				Stream.concat(otherMovies, Stream.of(updatedMovie)).sorted(MOVIE_ORDER).toList());
	}

	static ShowtimesView withTakenSeatCount(ShowtimesView showtimes, long screeningId, int takenSeatCount) {
		boolean containsScreening = showtimes.movies().stream()
				.flatMap(movie -> movie.screenings().stream())
				.anyMatch(showtime -> showtime.screeningId() == screeningId);
		if (!containsScreening) {
			throw new IncompleteReadModelException("showtime of screening " + screeningId);
		}
		return new ShowtimesView(
				showtimes.cinemaComplexId(),
				showtimes.date(),
				showtimes.movies().stream()
						.map(movie -> withTakenSeatCount(movie, screeningId, takenSeatCount))
						.toList());
	}

	private static MovieShowtimesView withTakenSeatCount(
			MovieShowtimesView movie, long screeningId, int takenSeatCount) {
		return new MovieShowtimesView(
				movie.movieId(),
				movie.title(),
				movie.durationInMinutes(),
				movie.ageRating(),
				movie.genres(),
				movie.screenings().stream()
						.map(showtime -> showtime.screeningId() == screeningId
								? withTakenSeatCount(showtime, takenSeatCount)
								: showtime)
						.toList());
	}

	private static ScreeningShowtimeView withTakenSeatCount(ScreeningShowtimeView showtime, int takenSeatCount) {
		return new ScreeningShowtimeView(
				showtime.screeningId(),
				showtime.auditoriumName(),
				showtime.screeningFormat(),
				showtime.startsAt(),
				showtime.seatPrice(),
				showtime.totalSeats() - takenSeatCount,
				showtime.totalSeats());
	}

	private static ScreeningShowtimeView toShowtime(ScreeningSnapshot screening, int takenSeatCount) {
		return new ScreeningShowtimeView(
				screening.screeningId(),
				screening.auditoriumName(),
				screening.screeningFormat(),
				screening.startsAt(),
				screening.seatPrice(),
				screening.totalSeats() - takenSeatCount,
				screening.totalSeats());
	}

}

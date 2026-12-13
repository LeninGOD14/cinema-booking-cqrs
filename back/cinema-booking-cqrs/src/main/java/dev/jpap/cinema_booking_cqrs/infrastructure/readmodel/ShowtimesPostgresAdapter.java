package dev.jpap.cinema_booking_cqrs.infrastructure.readmodel;

import dev.jpap.cinema_booking_cqrs.application.query.MovieShowtimesView;
import dev.jpap.cinema_booking_cqrs.application.query.ScreeningShowtimeView;
import dev.jpap.cinema_booking_cqrs.application.query.ShowtimesQueryPort;
import dev.jpap.cinema_booking_cqrs.application.query.ShowtimesView;
import dev.jpap.cinema_booking_cqrs.infrastructure.configuration.CinemaProperties;
import dev.jpap.cinema_booking_cqrs.infrastructure.logging.QueryExecutionLogger;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Repository
class ShowtimesPostgresAdapter implements ShowtimesQueryPort {

	private static final String SCREENINGS_OF_CINEMA_COMPLEX = """
			select movie.id as movie_id,
				   movie.title,
				   movie.duration_in_minutes,
				   movie.age_rating,
				   movie.genres,
				   screening.id as screening_id,
				   auditorium.name as auditorium_name,
				   screening.screening_format,
				   screening.starts_at,
				   screening.seat_price,
				   auditorium.row_count * auditorium.seats_per_row as total_seats,
				   (select count(*)
					from screening_sold_seat
					where screening_sold_seat.screening_id = screening.id) as sold_seats
			from screening
			join auditorium on auditorium.id = screening.auditorium_id
			join movie on movie.id = screening.movie_id
			where auditorium.cinema_complex_id = :cinemaComplexId
			  and screening.starts_at >= :dayStart
			  and screening.starts_at < :nextDayStart
			order by movie.title, screening.starts_at, screening.id
			""";

	private final JdbcClient jdbcClient;
	private final QueryExecutionLogger queryExecutionLogger;
	private final ZoneId timeZone;

	ShowtimesPostgresAdapter(
			JdbcClient jdbcClient, QueryExecutionLogger queryExecutionLogger, CinemaProperties cinemaProperties) {
		this.jdbcClient = jdbcClient;
		this.queryExecutionLogger = queryExecutionLogger;
		this.timeZone = cinemaProperties.timeZone();
	}

	@Override
	public ShowtimesView findShowtimes(long cinemaComplexId, LocalDate date) {
		return queryExecutionLogger.measure(
				"Showtimes cinemaComplex=%d date=%s".formatted(cinemaComplexId, date),
				"postgres",
				() -> new ShowtimesView(cinemaComplexId, date, queryMovies(cinemaComplexId, date)));
	}

	private List<MovieShowtimesView> queryMovies(long cinemaComplexId, LocalDate date) {
		Map<Long, MovieShowtimesView> moviesById = new LinkedHashMap<>();
		jdbcClient.sql(SCREENINGS_OF_CINEMA_COMPLEX)
				.param("cinemaComplexId", cinemaComplexId)
				.param("dayStart", startOfDay(date))
				.param("nextDayStart", startOfDay(date.plusDays(1)))
				.query(resultSet -> {
					MovieShowtimesView movie = readMovieWithoutScreenings(resultSet);
					moviesById.putIfAbsent(movie.movieId(), movie);
					moviesById.get(movie.movieId()).screenings().add(readScreening(resultSet));
				});
		return List.copyOf(moviesById.values());
	}

	private OffsetDateTime startOfDay(LocalDate date) {
		return date.atStartOfDay(timeZone).toOffsetDateTime();
	}

	private static MovieShowtimesView readMovieWithoutScreenings(ResultSet resultSet) throws SQLException {
		return new MovieShowtimesView(
				resultSet.getLong("movie_id"),
				resultSet.getString("title"),
				resultSet.getInt("duration_in_minutes"),
				resultSet.getString("age_rating"),
				ResultSetColumns.readTexts(resultSet, "genres"),
				new ArrayList<>());
	}

	private static ScreeningShowtimeView readScreening(ResultSet resultSet) throws SQLException {
		int totalSeats = resultSet.getInt("total_seats");
		return new ScreeningShowtimeView(
				resultSet.getLong("screening_id"),
				resultSet.getString("auditorium_name"),
				resultSet.getString("screening_format"),
				ResultSetColumns.readInstant(resultSet, "starts_at"),
				resultSet.getBigDecimal("seat_price"),
				totalSeats - resultSet.getInt("sold_seats"),
				totalSeats);
	}

}

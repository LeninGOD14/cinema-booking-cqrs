package dev.jpap.cinema_booking_cqrs.infrastructure.readmodel;

import dev.jpap.cinema_booking_cqrs.application.query.SeatMapQueryPort;
import dev.jpap.cinema_booking_cqrs.application.query.SeatMapView;
import dev.jpap.cinema_booking_cqrs.infrastructure.logging.QueryExecutionLogger;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

@Repository
class SeatMapPostgresAdapter implements SeatMapQueryPort {

	private static final String SEAT_MAP_OF_SCREENING = """
			select screening.id as screening_id,
				   movie.title as movie_title,
				   cinema_complex.name as cinema_complex_name,
				   auditorium.name as auditorium_name,
				   screening.screening_format,
				   screening.starts_at,
				   screening.seat_price,
				   auditorium.row_count,
				   auditorium.seats_per_row,
				   array(select seat_code
						 from screening_sold_seat
						 where screening_sold_seat.screening_id = screening.id
						 order by left(seat_code, 1), cast(substring(seat_code from 2) as integer)) as taken_seats
			from screening
			join movie on movie.id = screening.movie_id
			join auditorium on auditorium.id = screening.auditorium_id
			join cinema_complex on cinema_complex.id = auditorium.cinema_complex_id
			where screening.id = :screeningId
			""";

	private final JdbcClient jdbcClient;
	private final QueryExecutionLogger queryExecutionLogger;

	SeatMapPostgresAdapter(JdbcClient jdbcClient, QueryExecutionLogger queryExecutionLogger) {
		this.jdbcClient = jdbcClient;
		this.queryExecutionLogger = queryExecutionLogger;
	}

	@Override
	public Optional<SeatMapView> findSeatMap(long screeningId) {
		return queryExecutionLogger.measure(
				"SeatMap screening=" + screeningId,
				"postgres",
				() -> jdbcClient.sql(SEAT_MAP_OF_SCREENING)
						.param("screeningId", screeningId)
						.query(SeatMapPostgresAdapter::readSeatMap)
						.optional());
	}

	private static SeatMapView readSeatMap(ResultSet resultSet, int rowNumber) throws SQLException {
		return new SeatMapView(
				resultSet.getLong("screening_id"),
				resultSet.getString("movie_title"),
				resultSet.getString("cinema_complex_name"),
				resultSet.getString("auditorium_name"),
				resultSet.getString("screening_format"),
				ResultSetColumns.readInstant(resultSet, "starts_at"),
				resultSet.getBigDecimal("seat_price"),
				resultSet.getInt("row_count"),
				resultSet.getInt("seats_per_row"),
				ResultSetColumns.readTexts(resultSet, "taken_seats"));
	}

}

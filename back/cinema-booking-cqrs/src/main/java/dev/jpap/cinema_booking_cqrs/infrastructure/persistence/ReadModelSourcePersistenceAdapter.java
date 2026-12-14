package dev.jpap.cinema_booking_cqrs.infrastructure.persistence;

import dev.jpap.cinema_booking_cqrs.application.projection.CustomerTicketSnapshot;
import dev.jpap.cinema_booking_cqrs.application.projection.ReadModelSnapshot;
import dev.jpap.cinema_booking_cqrs.application.projection.ReadModelSource;
import dev.jpap.cinema_booking_cqrs.application.projection.ScreeningSnapshot;
import dev.jpap.cinema_booking_cqrs.application.query.CinemaComplexView;
import dev.jpap.cinema_booking_cqrs.application.query.CityView;
import dev.jpap.cinema_booking_cqrs.application.query.CustomerTicketView;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Repository
class ReadModelSourcePersistenceAdapter implements ReadModelSource {

	private static final String CINEMA_COMPLEXES_BY_CITY = """
			select city.id as city_id,
				   city.name as city_name,
				   cinema_complex.id as cinema_complex_id,
				   cinema_complex.name as cinema_complex_name,
				   cinema_complex.address
			from city
			join cinema_complex on cinema_complex.city_id = city.id
			order by city.id, cinema_complex.id
			""";

	private static final String ALL_SCREENINGS = """
			select screening.id as screening_id,
				   movie.id as movie_id,
				   movie.title as movie_title,
				   movie.duration_in_minutes,
				   movie.age_rating,
				   movie.genres,
				   cinema_complex.id as cinema_complex_id,
				   cinema_complex.name as cinema_complex_name,
				   auditorium.name as auditorium_name,
				   screening.screening_format,
				   screening.starts_at,
				   screening.seat_price,
				   auditorium.row_count,
				   auditorium.seats_per_row,
				   array(select seat_code
						 from screening_sold_seat
						 where screening_sold_seat.screening_id = screening.id) as taken_seats
			from screening
			join movie on movie.id = screening.movie_id
			join auditorium on auditorium.id = screening.auditorium_id
			join cinema_complex on cinema_complex.id = auditorium.cinema_complex_id
			""";

	private static final String ONE_SCREENING = ALL_SCREENINGS + "where screening.id = :screeningId";

	private static final String SCREENINGS_STARTING_BETWEEN = ALL_SCREENINGS
			+ "where screening.starts_at >= :periodStart and screening.starts_at < :periodEnd";

	private static final String LATEST_SCREENING_ID = "select id from screening order by id desc limit 1";

	private static final String ALL_CUSTOMER_TICKETS = """
			select ticket_purchase.customer_id,
			       screening.movie_id,
				   ticket_purchase.id as ticket_purchase_id,
				   ticket_purchase.status,
				   movie.title as movie_title,
				   cinema_complex.name as cinema_complex_name,
				   auditorium.name as auditorium_name,
				   screening.screening_format,
				   screening.starts_at,
				   array(select seat_code
						 from ticket_purchase_seat
						 where ticket_purchase_seat.ticket_purchase_id = ticket_purchase.id
						 order by left(seat_code, 1), cast(substring(seat_code from 2) as integer)) as seat_codes,
				   ticket_purchase.total,
				   ticket_purchase.purchased_at
			from ticket_purchase
			join screening on screening.id = ticket_purchase.screening_id
			join movie on movie.id = screening.movie_id
			join auditorium on auditorium.id = screening.auditorium_id
			join cinema_complex on cinema_complex.id = auditorium.cinema_complex_id
			""";

	private final JdbcClient jdbcClient;

	ReadModelSourcePersistenceAdapter(JdbcClient jdbcClient) {
		this.jdbcClient = jdbcClient;
	}

	@Override
	public ReadModelSnapshot readSnapshot() {
		return new ReadModelSnapshot(
				queryCities(),
				jdbcClient.sql(ALL_SCREENINGS).query(ReadModelSourcePersistenceAdapter::readScreening).list(),
				jdbcClient.sql(ALL_CUSTOMER_TICKETS)
						.query(ReadModelSourcePersistenceAdapter::readCustomerTicket)
						.list());
	}

	@Override
	public Optional<ScreeningSnapshot> findScreening(long screeningId) {
		return jdbcClient.sql(ONE_SCREENING)
				.param("screeningId", screeningId)
				.query(ReadModelSourcePersistenceAdapter::readScreening)
				.optional();
	}

	@Override
	public List<ScreeningSnapshot> findScreeningsStartingBetween(Instant periodStart, Instant periodEnd) {
		return jdbcClient.sql(SCREENINGS_STARTING_BETWEEN)
				.param("periodStart", periodStart.atOffset(ZoneOffset.UTC))
				.param("periodEnd", periodEnd.atOffset(ZoneOffset.UTC))
				.query(ReadModelSourcePersistenceAdapter::readScreening)
				.list();
	}

	@Override
	public Optional<Long> findLatestScreeningId() {
		return jdbcClient.sql(LATEST_SCREENING_ID).query(Long.class).optional();
	}

	private List<CityView> queryCities() {
		Map<Long, CityView> citiesById = new LinkedHashMap<>();
		jdbcClient.sql(CINEMA_COMPLEXES_BY_CITY).query(resultSet -> {
			long cityId = resultSet.getLong("city_id");
			String cityName = resultSet.getString("city_name");
			citiesById
					.computeIfAbsent(cityId, newCityId -> new CityView(newCityId, cityName, new ArrayList<>()))
					.cinemaComplexes()
					.add(new CinemaComplexView(
							resultSet.getLong("cinema_complex_id"),
							resultSet.getString("cinema_complex_name"),
							resultSet.getString("address")));
		});
		return List.copyOf(citiesById.values());
	}

	private static ScreeningSnapshot readScreening(ResultSet resultSet, int rowNumber) throws SQLException {
		return new ScreeningSnapshot(
				resultSet.getLong("screening_id"),
				resultSet.getLong("movie_id"),
				resultSet.getString("movie_title"),
				resultSet.getInt("duration_in_minutes"),
				resultSet.getString("age_rating"),
				ResultSetColumns.readTexts(resultSet, "genres"),
				resultSet.getLong("cinema_complex_id"),
				resultSet.getString("cinema_complex_name"),
				resultSet.getString("auditorium_name"),
				resultSet.getString("screening_format"),
				ResultSetColumns.readInstant(resultSet, "starts_at"),
				resultSet.getBigDecimal("seat_price"),
				resultSet.getInt("row_count"),
				resultSet.getInt("seats_per_row"),
				ResultSetColumns.readTexts(resultSet, "taken_seats"));
	}

	private static CustomerTicketSnapshot readCustomerTicket(ResultSet resultSet, int rowNumber)
			throws SQLException {
		return new CustomerTicketSnapshot(
				resultSet.getLong("customer_id"),
				resultSet.getLong("movie_id"),
				new CustomerTicketView(
						resultSet.getObject("ticket_purchase_id", UUID.class),
						resultSet.getString("status"),
						resultSet.getString("movie_title"),
						resultSet.getString("cinema_complex_name"),
						resultSet.getString("auditorium_name"),
						resultSet.getString("screening_format"),
						ResultSetColumns.readInstant(resultSet, "starts_at"),
						ResultSetColumns.readTexts(resultSet, "seat_codes"),
						resultSet.getBigDecimal("total"),
						ResultSetColumns.readInstant(resultSet, "purchased_at")));
	}

}

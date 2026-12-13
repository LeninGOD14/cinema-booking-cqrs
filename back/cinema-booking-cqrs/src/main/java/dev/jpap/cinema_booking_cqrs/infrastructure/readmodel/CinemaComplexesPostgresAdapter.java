package dev.jpap.cinema_booking_cqrs.infrastructure.readmodel;

import dev.jpap.cinema_booking_cqrs.application.query.CinemaComplexView;
import dev.jpap.cinema_booking_cqrs.application.query.CinemaComplexesQueryPort;
import dev.jpap.cinema_booking_cqrs.application.query.CityView;
import dev.jpap.cinema_booking_cqrs.infrastructure.logging.QueryExecutionLogger;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Repository
class CinemaComplexesPostgresAdapter implements CinemaComplexesQueryPort {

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

	private final JdbcClient jdbcClient;
	private final QueryExecutionLogger queryExecutionLogger;

	CinemaComplexesPostgresAdapter(JdbcClient jdbcClient, QueryExecutionLogger queryExecutionLogger) {
		this.jdbcClient = jdbcClient;
		this.queryExecutionLogger = queryExecutionLogger;
	}

	@Override
	public List<CityView> findCitiesWithCinemaComplexes() {
		return queryExecutionLogger.measure("CinemaComplexes", "postgres", this::queryCities);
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

}

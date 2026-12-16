package dev.jpap.cinema_booking_cqrs.infrastructure.readmodel;

import dev.jpap.cinema_booking_cqrs.application.query.CinemaComplexView;
import dev.jpap.cinema_booking_cqrs.application.query.CinemaComplexesQueryPort;
import dev.jpap.cinema_booking_cqrs.infrastructure.logging.QueryExecutionLogger;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;

@Repository
class CinemaComplexesRedisAdapter implements CinemaComplexesQueryPort {

	private final StringRedisTemplate stringRedisTemplate;
	private final JsonMapper jsonMapper;
	private final QueryExecutionLogger queryExecutionLogger;

	CinemaComplexesRedisAdapter(
			StringRedisTemplate stringRedisTemplate,
			JsonMapper jsonMapper,
			QueryExecutionLogger queryExecutionLogger) {
		this.stringRedisTemplate = stringRedisTemplate;
		this.jsonMapper = jsonMapper;
		this.queryExecutionLogger = queryExecutionLogger;
	}

	@Override
	public List<CinemaComplexView> findCinemaComplexes() {
		return queryExecutionLogger.measure("CinemaComplexes", "redis", this::readCinemaComplexes);
	}

	private List<CinemaComplexView> readCinemaComplexes() {
		String cinemaComplexesJson = stringRedisTemplate.opsForValue().get(ReadModelKeys.CINEMA_COMPLEXES);
		return cinemaComplexesJson == null
				? List.of()
				: List.of(jsonMapper.readValue(cinemaComplexesJson, CinemaComplexView[].class));
	}

}

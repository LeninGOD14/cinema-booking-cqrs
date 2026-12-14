package dev.jpap.cinema_booking_cqrs.infrastructure.readmodel;

import dev.jpap.cinema_booking_cqrs.application.query.ShowtimesQueryPort;
import dev.jpap.cinema_booking_cqrs.application.query.ShowtimesView;
import dev.jpap.cinema_booking_cqrs.infrastructure.logging.QueryExecutionLogger;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDate;
import java.util.List;

@Repository
class ShowtimesRedisAdapter implements ShowtimesQueryPort {

	private final StringRedisTemplate stringRedisTemplate;
	private final JsonMapper jsonMapper;
	private final QueryExecutionLogger queryExecutionLogger;

	ShowtimesRedisAdapter(
			StringRedisTemplate stringRedisTemplate,
			JsonMapper jsonMapper,
			QueryExecutionLogger queryExecutionLogger) {
		this.stringRedisTemplate = stringRedisTemplate;
		this.jsonMapper = jsonMapper;
		this.queryExecutionLogger = queryExecutionLogger;
	}

	@Override
	public ShowtimesView findShowtimes(long cinemaComplexId, LocalDate date) {
		return queryExecutionLogger.measure(
				"Showtimes cinemaComplex=%d date=%s".formatted(cinemaComplexId, date),
				"redis",
				() -> readShowtimes(cinemaComplexId, date));
	}

	private ShowtimesView readShowtimes(long cinemaComplexId, LocalDate date) {
		String showtimesJson =
				stringRedisTemplate.opsForValue().get(ReadModelKeys.showtimes(cinemaComplexId, date));
		return showtimesJson == null
				? new ShowtimesView(cinemaComplexId, date, List.of())
				: jsonMapper.readValue(showtimesJson, ShowtimesView.class);
	}

}

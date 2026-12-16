package dev.jpap.cinema_booking_cqrs.infrastructure.readmodel;

import dev.jpap.cinema_booking_cqrs.application.query.SeatMapQueryPort;
import dev.jpap.cinema_booking_cqrs.application.query.SeatMapView;
import dev.jpap.cinema_booking_cqrs.infrastructure.logging.QueryExecutionLogger;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.json.JsonMapper;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Repository
class SeatMapRedisAdapter implements SeatMapQueryPort {

	private static final Comparator<String> ROW_THEN_NUMBER_ORDER = Comparator
			.<String, Character>comparing(seatCode -> seatCode.charAt(0))
			.thenComparing(seatCode -> Integer.parseInt(seatCode.substring(1)));

	private final StringRedisTemplate stringRedisTemplate;
	private final JsonMapper jsonMapper;
	private final QueryExecutionLogger queryExecutionLogger;

	SeatMapRedisAdapter(
			StringRedisTemplate stringRedisTemplate,
			JsonMapper jsonMapper,
			QueryExecutionLogger queryExecutionLogger) {
		this.stringRedisTemplate = stringRedisTemplate;
		this.jsonMapper = jsonMapper;
		this.queryExecutionLogger = queryExecutionLogger;
	}

	@Override
	public Optional<SeatMapView> findSeatMap(long screeningId) {
		return queryExecutionLogger.measure(
				"SeatMap screening=" + screeningId, "redis", () -> readSeatMap(screeningId));
	}

	private Optional<SeatMapView> readSeatMap(long screeningId) {
		return Optional.ofNullable(stringRedisTemplate.opsForValue().get(ReadModelKeys.seatMapLayout(screeningId)))
				.map(layoutJson -> jsonMapper.readValue(layoutJson, SeatMapLayout.class))
				.map(layout -> combine(layout, readTakenSeats(screeningId)));
	}

	private List<String> readTakenSeats(long screeningId) {
		return stringRedisTemplate.opsForSet().members(ReadModelKeys.takenSeats(screeningId)).stream()
				.sorted(ROW_THEN_NUMBER_ORDER)
				.toList();
	}

	private static SeatMapView combine(SeatMapLayout layout, List<String> takenSeats) {
		return new SeatMapView(
				layout.screeningId(),
				layout.movieTitle(),
				layout.cinemaComplexName(),
				layout.auditoriumName(),
				layout.screeningFormat(),
				layout.startsAt(),
				layout.seatPrice(),
				layout.rowCount(),
				layout.seatsPerRow(),
				takenSeats);
	}

}

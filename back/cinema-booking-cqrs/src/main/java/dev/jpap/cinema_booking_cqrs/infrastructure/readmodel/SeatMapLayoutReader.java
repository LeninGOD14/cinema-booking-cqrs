package dev.jpap.cinema_booking_cqrs.infrastructure.readmodel;

import dev.jpap.cinema_booking_cqrs.domain.screening.ScreeningId;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
class SeatMapLayoutReader {

	private final StringRedisTemplate stringRedisTemplate;
	private final JsonMapper jsonMapper;

	SeatMapLayoutReader(StringRedisTemplate stringRedisTemplate, JsonMapper jsonMapper) {
		this.stringRedisTemplate = stringRedisTemplate;
		this.jsonMapper = jsonMapper;
	}

	SeatMapLayout readRequiredLayout(ScreeningId screeningId) {
		String layoutJson =
				stringRedisTemplate.opsForValue().get(ReadModelKeys.seatMapLayout(screeningId.value()));
		if (layoutJson == null) {
			throw new IncompleteReadModelException("seat map layout of screening " + screeningId.value());
		}
		return jsonMapper.readValue(layoutJson, SeatMapLayout.class);
	}

}

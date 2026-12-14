package dev.jpap.cinema_booking_cqrs.infrastructure.readmodel;

import dev.jpap.cinema_booking_cqrs.application.projection.SynchronizationLagRecorder;
import dev.jpap.cinema_booking_cqrs.application.query.SynchronizationLagView;
import dev.jpap.cinema_booking_cqrs.application.query.SynchronizationLagsQueryPort;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;

@Repository
class SynchronizationLagsRedisAdapter implements SynchronizationLagRecorder, SynchronizationLagsQueryPort {

	private static final int MAXIMUM_LAG_COUNT = 50;

	private final StringRedisTemplate stringRedisTemplate;
	private final JsonMapper jsonMapper;

	SynchronizationLagsRedisAdapter(StringRedisTemplate stringRedisTemplate, JsonMapper jsonMapper) {
		this.stringRedisTemplate = stringRedisTemplate;
		this.jsonMapper = jsonMapper;
	}

	@Override
	public void record(SynchronizationLagView lag) {
		stringRedisTemplate.opsForList().leftPush(ReadModelKeys.RECENT_LAGS, jsonMapper.writeValueAsString(lag));
		stringRedisTemplate.opsForList().trim(ReadModelKeys.RECENT_LAGS, 0, MAXIMUM_LAG_COUNT - 1L);
	}

	@Override
	public List<SynchronizationLagView> findRecentLags() {
		return stringRedisTemplate.opsForList()
				.range(ReadModelKeys.RECENT_LAGS, 0, MAXIMUM_LAG_COUNT - 1L).stream()
				.map(lagJson -> jsonMapper.readValue(lagJson, SynchronizationLagView.class))
				.toList();
	}

}

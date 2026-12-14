package dev.jpap.cinema_booking_cqrs.infrastructure.readmodel;

import dev.jpap.cinema_booking_cqrs.application.projection.ReadModelProjector;
import dev.jpap.cinema_booking_cqrs.application.projection.ReadModelSource;
import dev.jpap.cinema_booking_cqrs.application.projection.ScreeningSnapshot;
import dev.jpap.cinema_booking_cqrs.application.query.ShowtimesView;
import dev.jpap.cinema_booking_cqrs.domain.catalog.CinemaComplexId;
import dev.jpap.cinema_booking_cqrs.domain.event.ScreeningScheduled;
import dev.jpap.cinema_booking_cqrs.domain.event.TicketPurchaseCancelled;
import dev.jpap.cinema_booking_cqrs.domain.event.TicketsPurchased;
import dev.jpap.cinema_booking_cqrs.domain.screening.ScreeningId;
import dev.jpap.cinema_booking_cqrs.domain.shared.DomainEvent;
import dev.jpap.cinema_booking_cqrs.infrastructure.configuration.CinemaProperties;
import org.springframework.core.annotation.Order;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.function.BiFunction;

@Component
@Order(2)
class ShowtimesProjector implements ReadModelProjector {

	private static final RedisScript<Boolean> REPLACE_WHEN_UNCHANGED = RedisScript.of("""
			local currentShowtimes = redis.call('GET', KEYS[1]) or ''
			local currentTakenSeatCount = redis.call('SCARD', KEYS[2])
			if currentShowtimes == ARGV[1] and currentTakenSeatCount == tonumber(ARGV[2]) then
				redis.call('SET', KEYS[1], ARGV[3])
				return 1
			end
			return 0
			""", Boolean.class);

	private final StringRedisTemplate stringRedisTemplate;
	private final JsonMapper jsonMapper;
	private final ReadModelSource readModelSource;
	private final ZoneId timeZone;

	ShowtimesProjector(
			StringRedisTemplate stringRedisTemplate,
			JsonMapper jsonMapper,
			ReadModelSource readModelSource,
			CinemaProperties cinemaProperties) {
		this.stringRedisTemplate = stringRedisTemplate;
		this.jsonMapper = jsonMapper;
		this.readModelSource = readModelSource;
		this.timeZone = cinemaProperties.timeZone();
	}

	@Override
	public boolean isInterestedIn(DomainEvent event) {
		return event instanceof ScreeningScheduled
				|| event instanceof TicketsPurchased
				|| event instanceof TicketPurchaseCancelled;
	}

	@Override
	public void project(DomainEvent event) {
		switch (event) {
			case ScreeningScheduled scheduled -> addScreening(scheduled);
			case TicketsPurchased purchased -> refreshAvailability(
					purchased.cinemaComplexId(), purchased.startsAt(), purchased.screeningId());
			case TicketPurchaseCancelled cancelled -> refreshAvailability(
					cancelled.cinemaComplexId(), cancelled.startsAt(), cancelled.screeningId());
			default -> throw new IllegalArgumentException("Unsupported event " + event.getClass().getSimpleName());
		}
	}

	private void addScreening(ScreeningScheduled scheduled) {
		long screeningId = scheduled.screeningId().value();
		ScreeningSnapshot screening = readModelSource.findScreening(screeningId)
				.orElseThrow(() -> new IncompleteReadModelException("source of screening " + screeningId));
		updateShowtimes(
				scheduled.cinemaComplexId(),
				scheduled.startsAt(),
				screeningId,
				(showtimes, takenSeatCount) ->
						ShowtimesComposer.withScreening(showtimes, screening, takenSeatCount));
	}

	private void refreshAvailability(CinemaComplexId cinemaComplexId, Instant startsAt, ScreeningId screeningId) {
		updateShowtimes(
				cinemaComplexId,
				startsAt,
				screeningId.value(),
				(showtimes, takenSeatCount) ->
						ShowtimesComposer.withTakenSeatCount(showtimes, screeningId.value(), takenSeatCount));
	}

	private void updateShowtimes(
			CinemaComplexId cinemaComplexId,
			Instant startsAt,
			long screeningId,
			BiFunction<ShowtimesView, Integer, ShowtimesView> update) {
		LocalDate date = LocalDate.ofInstant(startsAt, timeZone);
		String showtimesKey = ReadModelKeys.showtimes(cinemaComplexId.value(), date);
		String takenSeatsKey = ReadModelKeys.takenSeats(screeningId);
		boolean isReplaced = false;
		while (!isReplaced) {
			String currentJson = stringRedisTemplate.opsForValue().get(showtimesKey);
			int takenSeatCount = Math.toIntExact(stringRedisTemplate.opsForSet().size(takenSeatsKey));
			ShowtimesView currentShowtimes = currentJson == null
					? new ShowtimesView(cinemaComplexId.value(), date, List.of())
					: jsonMapper.readValue(currentJson, ShowtimesView.class);
			String updatedJson = jsonMapper.writeValueAsString(update.apply(currentShowtimes, takenSeatCount));
			isReplaced = stringRedisTemplate.execute(
					REPLACE_WHEN_UNCHANGED,
					List.of(showtimesKey, takenSeatsKey),
					currentJson == null ? "" : currentJson,
					Integer.toString(takenSeatCount),
					updatedJson);
		}
	}

}

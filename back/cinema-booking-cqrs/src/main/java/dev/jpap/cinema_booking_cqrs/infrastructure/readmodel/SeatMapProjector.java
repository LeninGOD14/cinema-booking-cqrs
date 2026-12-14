package dev.jpap.cinema_booking_cqrs.infrastructure.readmodel;

import dev.jpap.cinema_booking_cqrs.application.projection.ReadModelProjector;
import dev.jpap.cinema_booking_cqrs.application.projection.ReadModelSource;
import dev.jpap.cinema_booking_cqrs.application.projection.ScreeningSnapshot;
import dev.jpap.cinema_booking_cqrs.domain.event.ScreeningScheduled;
import dev.jpap.cinema_booking_cqrs.domain.event.TicketPurchaseCancelled;
import dev.jpap.cinema_booking_cqrs.domain.event.TicketsPurchased;
import dev.jpap.cinema_booking_cqrs.domain.screening.SeatCode;
import dev.jpap.cinema_booking_cqrs.domain.shared.DomainEvent;
import org.springframework.core.annotation.Order;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;

@Component
@Order(1)
class SeatMapProjector implements ReadModelProjector {

	private final StringRedisTemplate stringRedisTemplate;
	private final JsonMapper jsonMapper;
	private final ReadModelSource readModelSource;

	SeatMapProjector(
			StringRedisTemplate stringRedisTemplate, JsonMapper jsonMapper, ReadModelSource readModelSource) {
		this.stringRedisTemplate = stringRedisTemplate;
		this.jsonMapper = jsonMapper;
		this.readModelSource = readModelSource;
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
			case ScreeningScheduled scheduled -> storeLayout(scheduled.screeningId().value());
			case TicketsPurchased purchased -> stringRedisTemplate.opsForSet().add(
					ReadModelKeys.takenSeats(purchased.screeningId().value()), toSeatCodes(purchased.seats()));
			case TicketPurchaseCancelled cancelled -> stringRedisTemplate.opsForSet().remove(
					ReadModelKeys.takenSeats(cancelled.screeningId().value()),
					(Object[]) toSeatCodes(cancelled.releasedSeats()));
			default -> throw new IllegalArgumentException("Unsupported event " + event.getClass().getSimpleName());
		}
	}

	private void storeLayout(long screeningId) {
		ScreeningSnapshot screening = readModelSource.findScreening(screeningId)
				.orElseThrow(() -> new IncompleteReadModelException("source of screening " + screeningId));
		stringRedisTemplate.opsForValue().set(
				ReadModelKeys.seatMapLayout(screeningId), jsonMapper.writeValueAsString(SeatMapLayout.of(screening)));
	}

	private static String[] toSeatCodes(List<SeatCode> seats) {
		return seats.stream().map(SeatCode::toString).toArray(String[]::new);
	}

}

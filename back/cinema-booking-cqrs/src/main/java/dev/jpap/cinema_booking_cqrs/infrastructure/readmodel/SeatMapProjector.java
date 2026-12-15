package dev.jpap.cinema_booking_cqrs.infrastructure.readmodel;

import dev.jpap.cinema_booking_cqrs.application.projection.ReadModelProjector;
import dev.jpap.cinema_booking_cqrs.domain.event.TicketPurchaseCancelled;
import dev.jpap.cinema_booking_cqrs.domain.event.TicketsPurchased;
import dev.jpap.cinema_booking_cqrs.domain.screening.SeatCode;
import dev.jpap.cinema_booking_cqrs.domain.shared.DomainEvent;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
class SeatMapProjector implements ReadModelProjector {

	private final StringRedisTemplate stringRedisTemplate;

	SeatMapProjector(StringRedisTemplate stringRedisTemplate) {
		this.stringRedisTemplate = stringRedisTemplate;
	}

	@Override
	public boolean isInterestedIn(DomainEvent event) {
		return event instanceof TicketsPurchased || event instanceof TicketPurchaseCancelled;
	}

	@Override
	public void project(DomainEvent event) {
		switch (event) {
			case TicketsPurchased purchased -> stringRedisTemplate.opsForSet().add(
					ReadModelKeys.takenSeats(purchased.screeningId().value()), toSeatCodes(purchased.seats()));
			case TicketPurchaseCancelled cancelled -> stringRedisTemplate.opsForSet().remove(
					ReadModelKeys.takenSeats(cancelled.screeningId().value()),
					(Object[]) toSeatCodes(cancelled.releasedSeats()));
			default -> throw new IllegalArgumentException("Unsupported event " + event.getClass().getSimpleName());
		}
	}

	private static String[] toSeatCodes(List<SeatCode> seats) {
		return seats.stream().map(SeatCode::toString).toArray(String[]::new);
	}

}

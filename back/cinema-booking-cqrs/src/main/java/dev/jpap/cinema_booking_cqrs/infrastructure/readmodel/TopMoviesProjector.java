package dev.jpap.cinema_booking_cqrs.infrastructure.readmodel;

import dev.jpap.cinema_booking_cqrs.application.projection.ReadModelProjector;
import dev.jpap.cinema_booking_cqrs.domain.event.TicketPurchaseCancelled;
import dev.jpap.cinema_booking_cqrs.domain.event.TicketsPurchased;
import dev.jpap.cinema_booking_cqrs.domain.shared.DomainEvent;
import org.springframework.core.annotation.Order;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

@Component
@Order(4)
class TopMoviesProjector implements ReadModelProjector {

	private static final RedisScript<Boolean> COUNT_PURCHASE_ONCE = RedisScript.of("""
			if redis.call('HSETNX', KEYS[2], ARGV[2], ARGV[3]) == 1 then
				redis.call('ZINCRBY', KEYS[1], ARGV[3], ARGV[1])
			end
			return 1
			""", Boolean.class);

	private static final RedisScript<Boolean> DISCOUNT_PURCHASE_ONCE = RedisScript.of("""
			local countedTickets = redis.call('HGET', KEYS[2], ARGV[2])
			if countedTickets then
				redis.call('HDEL', KEYS[2], ARGV[2])
				redis.call('ZINCRBY', KEYS[1], -tonumber(countedTickets), ARGV[1])
				redis.call('ZREMRANGEBYSCORE', KEYS[1], '-inf', 0)
			end
			return 1
			""", Boolean.class);

	private final StringRedisTemplate stringRedisTemplate;
	private final SeatMapLayoutReader seatMapLayoutReader;
	private final ZoneId timeZone;

	TopMoviesProjector(
			StringRedisTemplate stringRedisTemplate, SeatMapLayoutReader seatMapLayoutReader, ZoneId timeZone) {
		this.stringRedisTemplate = stringRedisTemplate;
		this.seatMapLayoutReader = seatMapLayoutReader;
		this.timeZone = timeZone;
	}

	@Override
	public boolean isInterestedIn(DomainEvent event) {
		return event instanceof TicketsPurchased || event instanceof TicketPurchaseCancelled;
	}

	@Override
	public void project(DomainEvent event) {
		switch (event) {
			case TicketsPurchased purchased -> countPurchase(purchased);
			case TicketPurchaseCancelled cancelled -> stringRedisTemplate.execute(
					DISCOUNT_PURCHASE_ONCE,
					composeKeys(cancelled.purchasedAt()),
					Long.toString(cancelled.movieId().value()),
					cancelled.ticketPurchaseId().value().toString());
			default -> throw new IllegalArgumentException("Unsupported event " + event.getClass().getSimpleName());
		}
	}

	private void countPurchase(TicketsPurchased purchased) {
		String movieId = Long.toString(purchased.movieId().value());
		stringRedisTemplate.opsForHash().put(
				ReadModelKeys.MOVIE_TITLES,
				movieId,
				seatMapLayoutReader.readRequiredLayout(purchased.screeningId()).movieTitle());
		stringRedisTemplate.execute(
				COUNT_PURCHASE_ONCE,
				composeKeys(purchased.occurredAt()),
				movieId,
				purchased.ticketPurchaseId().value().toString(),
				Integer.toString(purchased.seats().size()));
	}

	private List<String> composeKeys(Instant purchasedAt) {
		LocalDate date = LocalDate.ofInstant(purchasedAt, timeZone);
		return List.of(ReadModelKeys.topMovies(date), ReadModelKeys.topMoviesCountedPurchases(date));
	}

}

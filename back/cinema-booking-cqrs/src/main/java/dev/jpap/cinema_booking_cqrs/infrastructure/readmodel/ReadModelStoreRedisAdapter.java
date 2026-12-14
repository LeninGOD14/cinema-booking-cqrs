package dev.jpap.cinema_booking_cqrs.infrastructure.readmodel;

import dev.jpap.cinema_booking_cqrs.application.projection.CustomerTicketSnapshot;
import dev.jpap.cinema_booking_cqrs.application.projection.ReadModelSnapshot;
import dev.jpap.cinema_booking_cqrs.application.projection.ReadModelStore;
import dev.jpap.cinema_booking_cqrs.application.projection.ScreeningSnapshot;
import dev.jpap.cinema_booking_cqrs.application.query.ShowtimesView;
import dev.jpap.cinema_booking_cqrs.infrastructure.configuration.CinemaProperties;
import org.springframework.data.redis.core.Cursor;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Repository
class ReadModelStoreRedisAdapter implements ReadModelStore {

	private static final ScanOptions EVERY_KEY =
			ScanOptions.scanOptions().match(ReadModelKeys.EVERY_KEY_PATTERN).count(500).build();

	private final StringRedisTemplate stringRedisTemplate;
	private final JsonMapper jsonMapper;
	private final ZoneId timeZone;

	ReadModelStoreRedisAdapter(
			StringRedisTemplate stringRedisTemplate, JsonMapper jsonMapper, CinemaProperties cinemaProperties) {
		this.stringRedisTemplate = stringRedisTemplate;
		this.jsonMapper = jsonMapper;
		this.timeZone = cinemaProperties.timeZone();
	}

	@Override
	public void replaceWith(ReadModelSnapshot snapshot) {
		Map<String, String> jsonByKey = composeJsonDocuments(snapshot);
		Set<String> outdatedKeys = findKeys();
		if (!outdatedKeys.isEmpty()) {
			stringRedisTemplate.delete(outdatedKeys);
		}
		stringRedisTemplate.opsForValue().multiSet(jsonByKey);
		snapshot.screenings().stream()
				.filter(screening -> !screening.takenSeats().isEmpty())
				.forEach(screening -> stringRedisTemplate.opsForSet().add(
						ReadModelKeys.takenSeats(screening.screeningId()),
						screening.takenSeats().toArray(String[]::new)));
		snapshot.customerTickets().stream()
				.collect(Collectors.groupingBy(CustomerTicketSnapshot::customerId))
				.forEach(this::storeCustomerTickets);
	}

	@Override
	public int countKeys() {
		return findKeys().size();
	}

	@Override
	public boolean containsScreening(long screeningId) {
		return stringRedisTemplate.hasKey(ReadModelKeys.seatMapLayout(screeningId));
	}

	private Map<String, String> composeJsonDocuments(ReadModelSnapshot snapshot) {
		Map<String, ShowtimesView> showtimesByKey = new HashMap<>();
		Map<String, String> jsonByKey = new HashMap<>();
		jsonByKey.put(ReadModelKeys.CINEMA_COMPLEXES, jsonMapper.writeValueAsString(snapshot.cities()));
		for (ScreeningSnapshot screening : snapshot.screenings()) {
			LocalDate date = LocalDate.ofInstant(screening.startsAt(), timeZone);
			String showtimesKey = ReadModelKeys.showtimes(screening.cinemaComplexId(), date);
			ShowtimesView currentShowtimes = showtimesByKey.getOrDefault(
					showtimesKey, new ShowtimesView(screening.cinemaComplexId(), date, List.of()));
			showtimesByKey.put(showtimesKey, ShowtimesComposer.withScreening(
					currentShowtimes, screening, screening.takenSeats().size()));
			jsonByKey.put(
					ReadModelKeys.seatMapLayout(screening.screeningId()),
					jsonMapper.writeValueAsString(SeatMapLayout.of(screening)));
		}
		showtimesByKey.forEach(
				(showtimesKey, showtimes) -> jsonByKey.put(showtimesKey, jsonMapper.writeValueAsString(showtimes)));
		return jsonByKey;
	}

	private void storeCustomerTickets(long customerId, List<CustomerTicketSnapshot> customerTickets) {
		Map<String, String> ticketJsonById = customerTickets.stream()
				.map(CustomerTicketSnapshot::ticket)
				.collect(Collectors.toMap(
						ticket -> ticket.ticketPurchaseId().toString(), jsonMapper::writeValueAsString));
		stringRedisTemplate.opsForHash().putAll(ReadModelKeys.customerTickets(customerId), ticketJsonById);
	}

	private Set<String> findKeys() {
		try (Cursor<String> keys = stringRedisTemplate.scan(EVERY_KEY)) {
			return keys.stream().collect(Collectors.toSet());
		}
	}

}

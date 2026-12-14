package dev.jpap.cinema_booking_cqrs.application.projection;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface ReadModelSource {

	ReadModelSnapshot readSnapshot();

	Optional<ScreeningSnapshot> findScreening(long screeningId);

	List<ScreeningSnapshot> findScreeningsStartingBetween(Instant periodStart, Instant periodEnd);

	Optional<Long> findLatestScreeningId();

}

package dev.jpap.cinema_booking_cqrs.application.projection;

import java.util.Optional;

public interface ReadModelSource {

	ReadModelSnapshot readSnapshot();

	Optional<ScreeningSnapshot> findScreening(long screeningId);

	Optional<Long> findLatestScreeningId();

}

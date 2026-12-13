package dev.jpap.cinema_booking_cqrs.domain.port;

import dev.jpap.cinema_booking_cqrs.domain.screening.Screening;
import dev.jpap.cinema_booking_cqrs.domain.screening.ScreeningId;

import java.util.Optional;

public interface ScreeningRepository {

	ScreeningId nextScreeningId();

	Optional<Screening> findById(ScreeningId screeningId);

	void save(Screening screening);

}

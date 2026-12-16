package dev.jpap.cinema_booking_cqrs.application.query;

import java.util.Optional;

public interface SeatMapQueryPort {

	Optional<SeatMapView> findSeatMap(long screeningId);

}

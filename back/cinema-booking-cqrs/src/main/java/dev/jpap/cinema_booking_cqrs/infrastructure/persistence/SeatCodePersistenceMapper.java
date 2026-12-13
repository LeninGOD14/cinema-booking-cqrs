package dev.jpap.cinema_booking_cqrs.infrastructure.persistence;

import dev.jpap.cinema_booking_cqrs.domain.screening.SeatCode;

import java.util.Collection;
import java.util.Set;
import java.util.stream.Collectors;

final class SeatCodePersistenceMapper {

	private SeatCodePersistenceMapper() {
	}

	static Set<SeatCode> toDomain(Collection<String> seatCodes) {
		return seatCodes.stream().map(SeatCode::parse).collect(Collectors.toSet());
	}

	static Set<String> toColumnTexts(Collection<SeatCode> seats) {
		return seats.stream().map(SeatCode::toString).collect(Collectors.toSet());
	}

}

package dev.jpap.cinema_booking_cqrs.application.query;

import java.time.LocalDate;

public interface ShowtimesQueryPort {

	ShowtimesView findShowtimes(long cinemaComplexId, LocalDate date);

}

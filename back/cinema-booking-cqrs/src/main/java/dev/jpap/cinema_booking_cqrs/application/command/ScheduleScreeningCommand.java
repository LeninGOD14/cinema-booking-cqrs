package dev.jpap.cinema_booking_cqrs.application.command;

import dev.jpap.cinema_booking_cqrs.domain.catalog.AuditoriumId;
import dev.jpap.cinema_booking_cqrs.domain.catalog.MovieId;

import java.time.Instant;

public record ScheduleScreeningCommand(MovieId movieId, AuditoriumId auditoriumId, Instant startsAt) {
}

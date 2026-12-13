package dev.jpap.cinema_booking_cqrs.infrastructure.web.command;

import jakarta.validation.constraints.NotNull;

import java.time.Instant;

record ScheduleScreeningRequest(
		@NotNull Long movieId,
		@NotNull Long auditoriumId,
		@NotNull Instant startsAt) {
}

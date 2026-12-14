package dev.jpap.cinema_booking_cqrs.infrastructure.web.administration;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.List;

record ConcurrentPurchasesRequest(
		@NotNull Long screeningId,
		@NotNull List<@NotNull String> seatCodes,
		@Min(1) @Max(50) int concurrentAttempts) {
}

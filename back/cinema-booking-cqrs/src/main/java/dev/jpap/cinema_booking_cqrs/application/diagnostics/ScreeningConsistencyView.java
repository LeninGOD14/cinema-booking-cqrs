package dev.jpap.cinema_booking_cqrs.application.diagnostics;

import java.util.List;

public record ScreeningConsistencyView(
		long screeningId,
		boolean consistent,
		List<String> postgresTakenSeats,
		List<String> redisTakenSeats,
		List<String> missingInRedis,
		List<String> unexpectedInRedis) {
}

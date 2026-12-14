package dev.jpap.cinema_booking_cqrs.application.diagnostics;

import java.util.Map;

public record ConcurrentPurchaseSummary(
		int confirmedCount, int rejectedCount, Map<String, Integer> rejectionsByRule) {
}

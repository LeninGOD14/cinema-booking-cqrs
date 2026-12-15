package dev.jpap.cinema_booking_cqrs.infrastructure.synchronization.ondemand;

public record ReadModelRebuildSummary(int keyCount, long totalMilliseconds) {
}

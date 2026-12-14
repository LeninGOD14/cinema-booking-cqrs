package dev.jpap.cinema_booking_cqrs.infrastructure.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("cinema.synchronization")
public record SynchronizationProperties(boolean rebuildOnStartupWhenEmpty) {
}

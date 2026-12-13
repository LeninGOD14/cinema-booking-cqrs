package dev.jpap.cinema_booking_cqrs.infrastructure.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.ZoneId;

@ConfigurationProperties("cinema")
public record CinemaProperties(ZoneId timeZone) {
}

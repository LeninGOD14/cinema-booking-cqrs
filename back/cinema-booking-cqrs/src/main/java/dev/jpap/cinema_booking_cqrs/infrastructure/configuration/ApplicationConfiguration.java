package dev.jpap.cinema_booking_cqrs.infrastructure.configuration;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.time.Clock;
import java.time.Duration;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;

@Configuration(proxyBeanMethods = false)
@EnableScheduling
@EnableConfigurationProperties({CinemaProperties.class, SynchronizationProperties.class})
class ApplicationConfiguration {

	private static final Duration POSTGRES_TIMESTAMP_PRECISION = Duration.of(1, ChronoUnit.MICROS);

	@Bean
	Clock clock() {
		return Clock.tick(Clock.systemUTC(), POSTGRES_TIMESTAMP_PRECISION);
	}

	@Bean
	ZoneId cinemaTimeZone(CinemaProperties cinemaProperties) {
		return cinemaProperties.timeZone();
	}

}

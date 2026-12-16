package dev.jpap.cinema_booking_cqrs.integration;

import dev.jpap.cinema_booking_cqrs.domain.screening.ScreeningId;
import org.springframework.jdbc.core.simple.JdbcClient;

import java.time.Instant;
import java.time.ZoneOffset;

final class TestScreenings {

	private static final String INSERT_SCREENING = """
			insert into screening (movie_id, auditorium_id, starts_at)
			values (:movieId, :auditoriumId, :startsAt)
			returning id
			""";

	private TestScreenings() {
	}

	static ScreeningId insertScreening(JdbcClient jdbcClient, long movieId, long auditoriumId, Instant startsAt) {
		long screeningId = jdbcClient.sql(INSERT_SCREENING)
				.param("movieId", movieId)
				.param("auditoriumId", auditoriumId)
				.param("startsAt", startsAt.atOffset(ZoneOffset.UTC))
				.query(Long.class)
				.single();
		return new ScreeningId(screeningId);
	}

}

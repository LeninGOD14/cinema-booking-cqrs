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

	private static final String START_SCREENING = """
			update screening
			set starts_at = now() - interval '1 hour' - id * interval '1 second'
			where id = :screeningId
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

	static void startScreening(JdbcClient jdbcClient, ScreeningId screeningId) {
		jdbcClient.sql(START_SCREENING).param("screeningId", screeningId.value()).update();
	}

}

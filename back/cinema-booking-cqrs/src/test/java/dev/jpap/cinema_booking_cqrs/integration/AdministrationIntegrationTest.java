package dev.jpap.cinema_booking_cqrs.integration;

import dev.jpap.cinema_booking_cqrs.application.query.BoxOfficeReportQueryPort;
import dev.jpap.cinema_booking_cqrs.domain.screening.ScreeningId;
import dev.jpap.cinema_booking_cqrs.infrastructure.synchronization.ondemand.ReadModelRebuilder;
import dev.jpap.cinema_booking_cqrs.infrastructure.synchronization.scheduled.BoxOfficeReportScheduledJob;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.ApplicationContext;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@AutoConfigureMockMvc
class AdministrationIntegrationTest {

	private static final ZoneId TIME_ZONE = ZoneId.of("America/Guayaquil");
	private static final long STANDARD_AUDITORIUM_ID = 7;

	@Autowired
	private MockMvcTester mockMvcTester;
	@Autowired
	private ApplicationContext applicationContext;
	@Autowired
	private JdbcClient jdbcClient;
	@Autowired
	private StringRedisTemplate stringRedisTemplate;
	@Autowired
	private ReadModelRebuilder readModelRebuilder;
	@Autowired
	private BoxOfficeReportScheduledJob boxOfficeReportScheduledJob;
	@Autowired
	private BoxOfficeReportQueryPort boxOfficeReportQueryPort;

	private ScreeningId screeningId;

	@BeforeEach
	void insertScreening() {
		screeningId = TestScreenings.insertScreening(
				jdbcClient, 1, STANDARD_AUDITORIUM_ID, Instant.now().plus(Duration.ofDays(60)));
		readModelRebuilder.rebuild();
	}

	@Test
	void shouldNotCreateKafkaBeansInImmediateMode() {
		assertThat(applicationContext.getBeanNamesForType(KafkaTemplate.class)).isEmpty();
		assertThat(mockMvcTester.get().uri("/api/administration/synchronization/status"))
				.hasStatus(HttpStatus.OK)
				.bodyJson().extractingPath("$.mode").isEqualTo("IMMEDIATE");
	}

	@Test
	void shouldReportSeatsThatOnlyExistInRedis() {
		assertThat(findConsistency()).bodyJson().extractingPath("$.consistent").isEqualTo(true);

		stringRedisTemplate.opsForSet().add("cinema:seat-map:%d:taken-seats".formatted(screeningId.value()), "C4");

		assertThat(findConsistency()).bodyJson().extractingPath("$.consistent").isEqualTo(false);
		assertThat(findConsistency()).bodyJson().extractingPath("$.unexpectedInRedis").asArray().containsExactly("C4");
	}

	@Test
	void shouldStoreTodayBoxOfficeReportForEveryCinemaComplex() {
		boxOfficeReportScheduledJob.updateTodayReport();

		assertThat(boxOfficeReportQueryPort.findBoxOfficeReport(LocalDate.now(TIME_ZONE)))
				.hasSize(3)
				.allSatisfy(cinemaComplex -> assertThat(cinemaComplex.screenings()).isNotEmpty());
	}

	private MvcTestResult findConsistency() {
		return mockMvcTester.get()
				.uri("/api/administration/diagnostics/screenings/{id}/consistency", screeningId.value())
				.exchange();
	}

}

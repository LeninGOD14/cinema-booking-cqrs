package dev.jpap.cinema_booking_cqrs.integration;

import dev.jpap.cinema_booking_cqrs.application.command.ScheduleScreeningCommand;
import dev.jpap.cinema_booking_cqrs.application.command.ScheduleScreeningCommandHandler;
import dev.jpap.cinema_booking_cqrs.application.projection.BoxOfficeReportUpdater;
import dev.jpap.cinema_booking_cqrs.application.query.BoxOfficeReportQueryPort;
import dev.jpap.cinema_booking_cqrs.domain.catalog.AuditoriumId;
import dev.jpap.cinema_booking_cqrs.domain.catalog.MovieId;
import dev.jpap.cinema_booking_cqrs.domain.screening.ScreeningId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.ApplicationContext;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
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

	@Autowired
	private MockMvcTester mockMvcTester;
	@Autowired
	private ApplicationContext applicationContext;
	@Autowired
	private StringRedisTemplate stringRedisTemplate;
	@Autowired
	private ScheduleScreeningCommandHandler scheduleScreeningCommandHandler;
	@Autowired
	private BoxOfficeReportUpdater boxOfficeReportUpdater;
	@Autowired
	private BoxOfficeReportQueryPort boxOfficeReportQueryPort;

	private ScreeningId screeningId;

	@BeforeEach
	void scheduleScreening() {
		screeningId = scheduleScreeningCommandHandler.scheduleScreening(new ScheduleScreeningCommand(
				new MovieId(1), new AuditoriumId(11), Instant.now().plus(Duration.ofDays(60))));
	}

	@Test
	void shouldNotCreateKafkaBeansInImmediateMode() {
		assertThat(applicationContext.getBeanNamesForType(KafkaTemplate.class)).isEmpty();
		assertThat(mockMvcTester.get().uri("/api/administration/synchronization/status"))
				.hasStatus(HttpStatus.OK)
				.bodyJson().extractingPath("$.mode").isEqualTo("IMMEDIATE");
	}

	@Test
	void shouldConfirmOnlyOneSimulatedPurchase() {
		MvcTestResult simulation = mockMvcTester.post().uri("/api/administration/simulations/concurrent-purchases")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"screeningId\":%d,\"seatCodes\":[\"A1\",\"A2\"],\"concurrentAttempts\":15}"
						.formatted(screeningId.value()))
				.exchange();

		assertThat(simulation).hasStatus(HttpStatus.OK);
		assertThat(simulation).bodyJson().extractingPath("$.confirmedCount").isEqualTo(1);
		assertThat(simulation).bodyJson().extractingPath("$.rejectionsByRule.SeatAlreadyTaken").isEqualTo(14);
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
		boxOfficeReportUpdater.updateTodayReport();

		assertThat(boxOfficeReportQueryPort.findBoxOfficeReport(LocalDate.now(TIME_ZONE)))
				.hasSize(4)
				.allSatisfy(cinemaComplex -> assertThat(cinemaComplex.screenings()).isNotEmpty());
	}

	private MvcTestResult findConsistency() {
		return mockMvcTester.get()
				.uri("/api/administration/diagnostics/screenings/{id}/consistency", screeningId.value())
				.exchange();
	}

}

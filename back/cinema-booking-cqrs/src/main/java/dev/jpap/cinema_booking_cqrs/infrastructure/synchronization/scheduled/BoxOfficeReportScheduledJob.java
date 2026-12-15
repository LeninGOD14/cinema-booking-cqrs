package dev.jpap.cinema_booking_cqrs.infrastructure.synchronization.scheduled;

import dev.jpap.cinema_booking_cqrs.application.query.CinemaComplexBoxOfficeView;
import dev.jpap.cinema_booking_cqrs.application.query.ScreeningOccupancyView;
import dev.jpap.cinema_booking_cqrs.domain.catalog.ScreeningFormat;
import dev.jpap.cinema_booking_cqrs.infrastructure.readmodel.ReadModelKeys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Component
public class BoxOfficeReportScheduledJob {

	private static final Logger JOB_LOGGER = LoggerFactory.getLogger("cinema.JOB");

	private static final String SCREENING_SALES_OF_THE_DAY = """
			select cinema_complex.id as cinema_complex_id,
			       cinema_complex.name as cinema_complex_name,
			       screening.id as screening_id,
			       movie.title as movie_title,
			       auditorium.name as auditorium_name,
			       auditorium.screening_format,
			       screening.starts_at,
			       auditorium.row_count * auditorium.seats_per_row as total_seats,
			       (select count(*)
			        from screening_sold_seat
			        where screening_sold_seat.screening_id = screening.id) as sold_seats
			from screening
			join movie on movie.id = screening.movie_id
			join auditorium on auditorium.id = screening.auditorium_id
			join cinema_complex on cinema_complex.id = auditorium.cinema_complex_id
			where screening.starts_at >= :dayStart and screening.starts_at < :dayEnd
			order by cinema_complex.id, screening.starts_at, auditorium.name
			""";

	private final JdbcClient jdbcClient;
	private final StringRedisTemplate stringRedisTemplate;
	private final JsonMapper jsonMapper;
	private final Clock clock;
	private final ZoneId timeZone;

	BoxOfficeReportScheduledJob(
			JdbcClient jdbcClient,
			StringRedisTemplate stringRedisTemplate,
			JsonMapper jsonMapper,
			Clock clock,
			ZoneId timeZone) {
		this.jdbcClient = jdbcClient;
		this.stringRedisTemplate = stringRedisTemplate;
		this.jsonMapper = jsonMapper;
		this.clock = clock;
		this.timeZone = timeZone;
	}

	@Scheduled(cron = "${cinema.synchronization.box-office-report.cron}")
	void updateBoxOfficeReportOnSchedule() {
		try {
			updateTodayReport();
		} catch (DataAccessException exception) {
			JOB_LOGGER.error("BoxOfficeReport failed cause={}", exception.getClass().getSimpleName());
		}
	}

	public void updateTodayReport() {
		long startedAtNanoseconds = System.nanoTime();
		LocalDate today = LocalDate.ofInstant(clock.instant(), timeZone);
		List<ScreeningSales> screeningSales = jdbcClient.sql(SCREENING_SALES_OF_THE_DAY)
				.param("dayStart", today.atStartOfDay(timeZone).toOffsetDateTime())
				.param("dayEnd", today.plusDays(1).atStartOfDay(timeZone).toOffsetDateTime())
				.query(BoxOfficeReportScheduledJob::readScreeningSales)
				.list();
		List<CinemaComplexBoxOfficeView> boxOfficeReport = screeningSales.stream()
				.collect(Collectors.groupingBy(ScreeningSales::cinemaComplexId, LinkedHashMap::new, Collectors.toList()))
				.values().stream()
				.map(this::summarizeCinemaComplex)
				.toList();
		boxOfficeReport.forEach(cinemaComplex -> stringRedisTemplate.opsForHash().put(
				ReadModelKeys.boxOfficeReport(today),
				Long.toString(cinemaComplex.cinemaComplexId()),
				jsonMapper.writeValueAsString(cinemaComplex)));
		JOB_LOGGER.info("BoxOfficeReport cinemaComplexes={} screenings={} total={}ms",
				boxOfficeReport.size(),
				screeningSales.size(),
				TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startedAtNanoseconds));
	}

	private CinemaComplexBoxOfficeView summarizeCinemaComplex(List<ScreeningSales> screeningSales) {
		ScreeningSales anyScreeningSales = screeningSales.getFirst();
		return new CinemaComplexBoxOfficeView(
				anyScreeningSales.cinemaComplexId(),
				anyScreeningSales.cinemaComplexName(),
				screeningSales.stream().mapToInt(sales -> sales.occupancy().soldSeats()).sum(),
				screeningSales.stream().map(ScreeningSales::revenue).reduce(BigDecimal.ZERO, BigDecimal::add),
				clock.instant(),
				screeningSales.stream().map(ScreeningSales::occupancy).toList());
	}

	private static ScreeningSales readScreeningSales(ResultSet resultSet, int rowNumber) throws SQLException {
		int soldSeats = resultSet.getInt("sold_seats");
		BigDecimal seatPrice = ScreeningFormat.valueOf(resultSet.getString("screening_format")).basePrice().amount();
		Instant startsAt = resultSet.getObject("starts_at", OffsetDateTime.class).toInstant();
		return new ScreeningSales(
				resultSet.getLong("cinema_complex_id"),
				resultSet.getString("cinema_complex_name"),
				seatPrice.multiply(BigDecimal.valueOf(soldSeats)),
				new ScreeningOccupancyView(
						resultSet.getLong("screening_id"),
						resultSet.getString("movie_title"),
						resultSet.getString("auditorium_name"),
						startsAt,
						soldSeats,
						resultSet.getInt("total_seats")));
	}

	private record ScreeningSales(
			long cinemaComplexId, String cinemaComplexName, BigDecimal revenue, ScreeningOccupancyView occupancy) {
	}

}

package dev.jpap.cinema_booking_cqrs.infrastructure.readmodel;

import dev.jpap.cinema_booking_cqrs.application.query.BoxOfficeReportQueryPort;
import dev.jpap.cinema_booking_cqrs.application.query.CinemaComplexBoxOfficeView;
import dev.jpap.cinema_booking_cqrs.infrastructure.logging.QueryExecutionLogger;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@Repository
class BoxOfficeReportRedisAdapter implements BoxOfficeReportQueryPort {

	private final StringRedisTemplate stringRedisTemplate;
	private final JsonMapper jsonMapper;
	private final QueryExecutionLogger queryExecutionLogger;

	BoxOfficeReportRedisAdapter(
			StringRedisTemplate stringRedisTemplate,
			JsonMapper jsonMapper,
			QueryExecutionLogger queryExecutionLogger) {
		this.stringRedisTemplate = stringRedisTemplate;
		this.jsonMapper = jsonMapper;
		this.queryExecutionLogger = queryExecutionLogger;
	}

	@Override
	public List<CinemaComplexBoxOfficeView> findBoxOfficeReport(LocalDate date) {
		return queryExecutionLogger.measure("BoxOfficeReport date=" + date, "redis", () -> readReport(date));
	}

	private List<CinemaComplexBoxOfficeView> readReport(LocalDate date) {
		return stringRedisTemplate.<String, String>opsForHash()
				.values(ReadModelKeys.boxOfficeReport(date)).stream()
				.map(cinemaComplexJson -> jsonMapper.readValue(cinemaComplexJson, CinemaComplexBoxOfficeView.class))
				.sorted(Comparator.comparing(CinemaComplexBoxOfficeView::cinemaComplexId))
				.toList();
	}

}

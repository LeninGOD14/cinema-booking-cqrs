package dev.jpap.cinema_booking_cqrs.application.projection;

import dev.jpap.cinema_booking_cqrs.application.query.CinemaComplexBoxOfficeView;
import dev.jpap.cinema_booking_cqrs.application.query.ScreeningOccupancyView;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Component
public class BoxOfficeReportUpdater {

	private static final Logger JOB_LOGGER = LoggerFactory.getLogger("cinema.JOB");

	private final ReadModelSource readModelSource;
	private final ReadModelStore readModelStore;
	private final ReadModelUpdateLock readModelUpdateLock;
	private final Clock clock;
	private final ZoneId timeZone;

	public BoxOfficeReportUpdater(
			ReadModelSource readModelSource,
			ReadModelStore readModelStore,
			ReadModelUpdateLock readModelUpdateLock,
			Clock clock,
			ZoneId timeZone) {
		this.readModelSource = readModelSource;
		this.readModelStore = readModelStore;
		this.readModelUpdateLock = readModelUpdateLock;
		this.clock = clock;
		this.timeZone = timeZone;
	}

	public void updateTodayReport() {
		long startedAtNanoseconds = System.nanoTime();
		LocalDate today = LocalDate.ofInstant(clock.instant(), timeZone);
		List<ScreeningSnapshot> screenings = readModelSource.findScreeningsStartingBetween(
				today.atStartOfDay(timeZone).toInstant(), today.plusDays(1).atStartOfDay(timeZone).toInstant());
		List<CinemaComplexBoxOfficeView> boxOfficeReport = screenings.stream()
				.collect(Collectors.groupingBy(ScreeningSnapshot::cinemaComplexId))
				.values().stream()
				.map(this::summarizeCinemaComplex)
				.toList();
		readModelUpdateLock.runProjection(() -> readModelStore.storeBoxOfficeReport(today, boxOfficeReport));
		JOB_LOGGER.info("BoxOfficeReport cinemaComplexes={} screenings={} total={}ms",
				boxOfficeReport.size(),
				screenings.size(),
				TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startedAtNanoseconds));
	}

	private CinemaComplexBoxOfficeView summarizeCinemaComplex(List<ScreeningSnapshot> screenings) {
		ScreeningSnapshot anyScreening = screenings.getFirst();
		return new CinemaComplexBoxOfficeView(
				anyScreening.cinemaComplexId(),
				anyScreening.cinemaComplexName(),
				screenings.stream().mapToInt(screening -> screening.takenSeats().size()).sum(),
				screenings.stream().map(BoxOfficeReportUpdater::calculateRevenue)
						.reduce(BigDecimal.ZERO, BigDecimal::add),
				clock.instant(),
				screenings.stream()
						.sorted(Comparator.comparing(ScreeningSnapshot::startsAt)
								.thenComparing(ScreeningSnapshot::auditoriumName))
						.map(BoxOfficeReportUpdater::describeOccupancy)
						.toList());
	}

	private static BigDecimal calculateRevenue(ScreeningSnapshot screening) {
		return screening.seatPrice().multiply(BigDecimal.valueOf(screening.takenSeats().size()));
	}

	private static ScreeningOccupancyView describeOccupancy(ScreeningSnapshot screening) {
		return new ScreeningOccupancyView(
				screening.screeningId(),
				screening.movieTitle(),
				screening.auditoriumName(),
				screening.startsAt(),
				screening.takenSeats().size(),
				screening.totalSeats());
	}

}

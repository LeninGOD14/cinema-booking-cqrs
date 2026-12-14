package dev.jpap.cinema_booking_cqrs.application.projection;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
public class ReadModelRebuilder {

	private static final Logger JOB_LOGGER = LoggerFactory.getLogger("cinema.JOB");

	private final ReadModelSource readModelSource;
	private final ReadModelStore readModelStore;
	private final ReadModelUpdateLock readModelUpdateLock;
	private final BoxOfficeReportUpdater boxOfficeReportUpdater;

	public ReadModelRebuilder(
			ReadModelSource readModelSource,
			ReadModelStore readModelStore,
			ReadModelUpdateLock readModelUpdateLock,
			BoxOfficeReportUpdater boxOfficeReportUpdater) {
		this.readModelSource = readModelSource;
		this.readModelStore = readModelStore;
		this.readModelUpdateLock = readModelUpdateLock;
		this.boxOfficeReportUpdater = boxOfficeReportUpdater;
	}

	public ReadModelRebuildSummary rebuild() {
		long startedAtNanoseconds = System.nanoTime();
		readModelUpdateLock.runRebuild(() -> readModelStore.replaceWith(readModelSource.readSnapshot()));
		boxOfficeReportUpdater.updateTodayReport();
		ReadModelRebuildSummary summary = new ReadModelRebuildSummary(
				readModelStore.countKeys(),
				TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startedAtNanoseconds));
		JOB_LOGGER.info("ReadModelRebuild keys={} total={}ms", summary.keyCount(), summary.totalMilliseconds());
		return summary;
	}

	public boolean isReadModelOutdated() {
		return !readModelStore.containsCatalog()
				|| readModelSource.findLatestScreeningId()
						.filter(screeningId -> !readModelStore.containsScreening(screeningId))
						.isPresent();
	}

}

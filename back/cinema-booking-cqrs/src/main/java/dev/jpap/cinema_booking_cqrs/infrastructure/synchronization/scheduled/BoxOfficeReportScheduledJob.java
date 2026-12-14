package dev.jpap.cinema_booking_cqrs.infrastructure.synchronization.scheduled;

import dev.jpap.cinema_booking_cqrs.application.projection.BoxOfficeReportUpdater;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
class BoxOfficeReportScheduledJob {

	private static final Logger JOB_LOGGER = LoggerFactory.getLogger("cinema.JOB");

	private final BoxOfficeReportUpdater boxOfficeReportUpdater;

	BoxOfficeReportScheduledJob(BoxOfficeReportUpdater boxOfficeReportUpdater) {
		this.boxOfficeReportUpdater = boxOfficeReportUpdater;
	}

	@Scheduled(cron = "${cinema.synchronization.box-office-report.cron}")
	void updateBoxOfficeReport() {
		try {
			boxOfficeReportUpdater.updateTodayReport();
		} catch (DataAccessException exception) {
			JOB_LOGGER.error("BoxOfficeReport failed cause={}", exception.getClass().getSimpleName());
		}
	}

}

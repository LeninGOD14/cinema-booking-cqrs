package dev.jpap.cinema_booking_cqrs.infrastructure.web.administration;

import dev.jpap.cinema_booking_cqrs.application.projection.SynchronizationMode;
import dev.jpap.cinema_booking_cqrs.application.query.SynchronizationLagView;

import java.util.List;

record SynchronizationStatusResponse(
		SynchronizationMode mode,
		long artificialDelayMilliseconds,
		String boxOfficeReportCron,
		List<SynchronizationLagView> recentLags) {
}

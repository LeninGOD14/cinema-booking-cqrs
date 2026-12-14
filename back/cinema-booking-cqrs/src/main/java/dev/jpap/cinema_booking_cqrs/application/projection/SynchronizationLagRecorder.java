package dev.jpap.cinema_booking_cqrs.application.projection;

import dev.jpap.cinema_booking_cqrs.application.query.SynchronizationLagView;

public interface SynchronizationLagRecorder {

	void record(SynchronizationLagView lag);

}

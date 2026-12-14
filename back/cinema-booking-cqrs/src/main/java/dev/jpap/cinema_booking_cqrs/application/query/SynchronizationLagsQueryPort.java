package dev.jpap.cinema_booking_cqrs.application.query;

import java.util.List;

public interface SynchronizationLagsQueryPort {

	List<SynchronizationLagView> findRecentLags();

}

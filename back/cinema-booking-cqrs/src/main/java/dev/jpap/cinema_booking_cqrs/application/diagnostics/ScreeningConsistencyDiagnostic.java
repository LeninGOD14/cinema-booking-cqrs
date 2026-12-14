package dev.jpap.cinema_booking_cqrs.application.diagnostics;

import dev.jpap.cinema_booking_cqrs.application.projection.ReadModelSource;
import dev.jpap.cinema_booking_cqrs.application.query.SeatMapQueryPort;
import dev.jpap.cinema_booking_cqrs.application.query.SeatMapView;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class ScreeningConsistencyDiagnostic {

	private final ReadModelSource readModelSource;
	private final SeatMapQueryPort seatMapQueryPort;

	public ScreeningConsistencyDiagnostic(ReadModelSource readModelSource, SeatMapQueryPort seatMapQueryPort) {
		this.readModelSource = readModelSource;
		this.seatMapQueryPort = seatMapQueryPort;
	}

	public Optional<ScreeningConsistencyView> compareTakenSeats(long screeningId) {
		return readModelSource.findScreening(screeningId).map(screening -> compare(
				screeningId,
				screening.takenSeats(),
				seatMapQueryPort.findSeatMap(screeningId).map(SeatMapView::takenSeats).orElse(List.of())));
	}

	private static ScreeningConsistencyView compare(
			long screeningId, List<String> postgresTakenSeats, List<String> redisTakenSeats) {
		List<String> missingInRedis = subtract(postgresTakenSeats, redisTakenSeats);
		List<String> unexpectedInRedis = subtract(redisTakenSeats, postgresTakenSeats);
		return new ScreeningConsistencyView(
				screeningId,
				missingInRedis.isEmpty() && unexpectedInRedis.isEmpty(),
				postgresTakenSeats,
				redisTakenSeats,
				missingInRedis,
				unexpectedInRedis);
	}

	private static List<String> subtract(List<String> seats, List<String> subtractedSeats) {
		return seats.stream().filter(seat -> !subtractedSeats.contains(seat)).toList();
	}

}

package dev.jpap.cinema_booking_cqrs.application.projection;

import dev.jpap.cinema_booking_cqrs.application.query.CinemaComplexBoxOfficeView;

import java.time.LocalDate;
import java.util.List;

public interface ReadModelStore {

	void replaceWith(ReadModelSnapshot snapshot);

	void storeBoxOfficeReport(LocalDate date, List<CinemaComplexBoxOfficeView> boxOfficeReport);

	int countKeys();

	boolean containsCatalog();

	boolean containsScreening(long screeningId);

}

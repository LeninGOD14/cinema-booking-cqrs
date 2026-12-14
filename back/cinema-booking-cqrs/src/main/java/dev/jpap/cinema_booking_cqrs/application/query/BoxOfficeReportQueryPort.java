package dev.jpap.cinema_booking_cqrs.application.query;

import java.time.LocalDate;
import java.util.List;

public interface BoxOfficeReportQueryPort {

	List<CinemaComplexBoxOfficeView> findBoxOfficeReport(LocalDate date);

}

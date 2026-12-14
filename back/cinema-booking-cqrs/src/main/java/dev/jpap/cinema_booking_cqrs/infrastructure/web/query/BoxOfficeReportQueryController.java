package dev.jpap.cinema_booking_cqrs.infrastructure.web.query;

import dev.jpap.cinema_booking_cqrs.application.query.BoxOfficeReportQueryPort;
import dev.jpap.cinema_booking_cqrs.application.query.CinemaComplexBoxOfficeView;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
class BoxOfficeReportQueryController {

	private final BoxOfficeReportQueryPort boxOfficeReportQueryPort;

	BoxOfficeReportQueryController(BoxOfficeReportQueryPort boxOfficeReportQueryPort) {
		this.boxOfficeReportQueryPort = boxOfficeReportQueryPort;
	}

	@GetMapping("/api/box-office-reports")
	List<CinemaComplexBoxOfficeView> findBoxOfficeReport(@RequestParam LocalDate date) {
		return boxOfficeReportQueryPort.findBoxOfficeReport(date);
	}

}

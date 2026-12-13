package dev.jpap.cinema_booking_cqrs.infrastructure.web.command;

import dev.jpap.cinema_booking_cqrs.application.command.ScheduleScreeningCommand;
import dev.jpap.cinema_booking_cqrs.application.command.ScheduleScreeningCommandHandler;
import dev.jpap.cinema_booking_cqrs.domain.catalog.AuditoriumId;
import dev.jpap.cinema_booking_cqrs.domain.catalog.MovieId;
import dev.jpap.cinema_booking_cqrs.domain.screening.ScreeningId;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/screenings")
class ScreeningCommandController {

	private final ScheduleScreeningCommandHandler scheduleScreeningCommandHandler;

	ScreeningCommandController(ScheduleScreeningCommandHandler scheduleScreeningCommandHandler) {
		this.scheduleScreeningCommandHandler = scheduleScreeningCommandHandler;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	ScheduleScreeningResponse scheduleScreening(@Valid @RequestBody ScheduleScreeningRequest request) {
		ScreeningId screeningId = scheduleScreeningCommandHandler.scheduleScreening(new ScheduleScreeningCommand(
				new MovieId(request.movieId()), new AuditoriumId(request.auditoriumId()), request.startsAt()));
		return new ScheduleScreeningResponse(screeningId.value());
	}

}

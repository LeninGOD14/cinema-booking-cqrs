package dev.jpap.cinema_booking_cqrs.application.command;

import dev.jpap.cinema_booking_cqrs.domain.catalog.Auditorium;
import dev.jpap.cinema_booking_cqrs.domain.exception.AuditoriumNotFoundException;
import dev.jpap.cinema_booking_cqrs.domain.exception.MovieNotFoundException;
import dev.jpap.cinema_booking_cqrs.domain.port.CatalogRepository;
import dev.jpap.cinema_booking_cqrs.domain.port.DomainEventPublisher;
import dev.jpap.cinema_booking_cqrs.domain.port.ScreeningRepository;
import dev.jpap.cinema_booking_cqrs.domain.screening.Screening;
import dev.jpap.cinema_booking_cqrs.domain.screening.ScreeningId;
import org.springframework.stereotype.Component;

import java.time.Clock;

@Component
public class ScheduleScreeningCommandHandler {

	private final TransactionalCommandExecution commandExecution;
	private final CatalogRepository catalogRepository;
	private final ScreeningRepository screeningRepository;
	private final DomainEventPublisher domainEventPublisher;
	private final Clock clock;

	public ScheduleScreeningCommandHandler(
			TransactionalCommandExecution commandExecution,
			CatalogRepository catalogRepository,
			ScreeningRepository screeningRepository,
			DomainEventPublisher domainEventPublisher,
			Clock clock) {
		this.commandExecution = commandExecution;
		this.catalogRepository = catalogRepository;
		this.screeningRepository = screeningRepository;
		this.domainEventPublisher = domainEventPublisher;
		this.clock = clock;
	}

	public ScreeningId scheduleScreening(ScheduleScreeningCommand command) {
		ScreeningId screeningId = screeningRepository.nextScreeningId();
		CommandLogDescription logDescription = new CommandLogDescription(
				"ScheduleScreening",
				"screening=" + screeningId.value(),
				"movie=%d auditorium=%d startsAt=%s".formatted(
						command.movieId().value(), command.auditoriumId().value(), command.startsAt()));
		commandExecution.execute(logDescription, () -> scheduleAndStore(screeningId, command));
		return screeningId;
	}

	private void scheduleAndStore(ScreeningId screeningId, ScheduleScreeningCommand command) {
		if (catalogRepository.findMovie(command.movieId()).isEmpty()) {
			throw new MovieNotFoundException(command.movieId());
		}
		Auditorium auditorium = catalogRepository.findAuditorium(command.auditoriumId())
				.orElseThrow(() -> new AuditoriumNotFoundException(command.auditoriumId()));
		Screening screening = Screening.schedule(
				screeningId, command.movieId(), auditorium, command.startsAt(), clock.instant());
		screeningRepository.save(screening);
		domainEventPublisher.publish(screening.releaseRegisteredEvents());
	}

}

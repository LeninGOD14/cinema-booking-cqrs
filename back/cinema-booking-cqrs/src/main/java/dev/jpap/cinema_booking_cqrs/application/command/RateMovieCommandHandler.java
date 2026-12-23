package dev.jpap.cinema_booking_cqrs.application.command;

import dev.jpap.cinema_booking_cqrs.application.correlation.CorrelationContext;
import dev.jpap.cinema_booking_cqrs.domain.exception.NotFoundException;
import dev.jpap.cinema_booking_cqrs.domain.port.CustomerRepository;
import dev.jpap.cinema_booking_cqrs.domain.port.DomainEventPublisher;
import dev.jpap.cinema_booking_cqrs.domain.port.MovieRatingRepository;
import dev.jpap.cinema_booking_cqrs.domain.port.ScreeningRepository;
import dev.jpap.cinema_booking_cqrs.domain.port.TicketPurchaseRepository;
import dev.jpap.cinema_booking_cqrs.domain.purchase.TicketPurchase;
import dev.jpap.cinema_booking_cqrs.domain.rating.MovieRating;
import dev.jpap.cinema_booking_cqrs.domain.rating.MovieRatingId;
import dev.jpap.cinema_booking_cqrs.domain.screening.Screening;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.util.List;
import java.util.Optional;

@Component
public class RateMovieCommandHandler {

	private final TransactionalCommandExecution commandExecution;
	private final CustomerRepository customerRepository;
	private final ScreeningRepository screeningRepository;
	private final TicketPurchaseRepository ticketPurchaseRepository;
	private final MovieRatingRepository movieRatingRepository;
	private final DomainEventPublisher domainEventPublisher;
	private final Clock clock;

	public RateMovieCommandHandler(
			TransactionalCommandExecution commandExecution,
			CustomerRepository customerRepository,
			ScreeningRepository screeningRepository,
			TicketPurchaseRepository ticketPurchaseRepository,
			MovieRatingRepository movieRatingRepository,
			DomainEventPublisher domainEventPublisher,
			Clock clock) {
		this.commandExecution = commandExecution;
		this.customerRepository = customerRepository;
		this.screeningRepository = screeningRepository;
		this.ticketPurchaseRepository = ticketPurchaseRepository;
		this.movieRatingRepository = movieRatingRepository;
		this.domainEventPublisher = domainEventPublisher;
		this.clock = clock;
	}

	public MovieRatingId rateMovie(RateMovieCommand command) {
		String commandParameters = "screening=%d customer=%d stars=%d".formatted(
				command.screeningId().value(), command.customerId().value(), command.stars().value());
		return commandExecution.executeReturning("RateMovie", commandParameters, () -> rateAndStore(command));
	}

	private MovieRatingId rateAndStore(RateMovieCommand command) {
		if (!customerRepository.exists(command.customerId())) {
			throw new NotFoundException("Customer", command.customerId().value());
		}
		Screening screening = screeningRepository.findById(command.screeningId())
				.orElseThrow(() -> new NotFoundException("Screening", command.screeningId().value()));
		List<TicketPurchase> ticketPurchases =
				ticketPurchaseRepository.findByCustomerAndScreening(command.customerId(), command.screeningId());
		MovieRating movieRating = rateOrReplace(command, screening, ticketPurchases);
		CorrelationContext.replaceWith(movieRating.id().value().toString());
		movieRatingRepository.save(movieRating);
		domainEventPublisher.publish(movieRating.releaseRegisteredEvents());
		return movieRating.id();
	}

	private MovieRating rateOrReplace(
			RateMovieCommand command, Screening screening, List<TicketPurchase> ticketPurchases) {
		Optional<MovieRating> previousRating =
				movieRatingRepository.findByMovieAndCustomer(screening.movieId(), command.customerId());
		previousRating.ifPresent(movieRating ->
				movieRating.replaceStars(screening, ticketPurchases, command.stars(), clock.instant()));
		return previousRating.orElseGet(() -> MovieRating.rateWatchedMovie(
				MovieRatingId.generate(),
				command.customerId(),
				screening,
				ticketPurchases,
				command.stars(),
				clock.instant()));
	}
}

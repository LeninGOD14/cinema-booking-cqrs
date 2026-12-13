package dev.jpap.cinema_booking_cqrs.domain.screening;

import dev.jpap.cinema_booking_cqrs.domain.catalog.Auditorium;
import dev.jpap.cinema_booking_cqrs.domain.catalog.AuditoriumId;
import dev.jpap.cinema_booking_cqrs.domain.catalog.CinemaComplexId;
import dev.jpap.cinema_booking_cqrs.domain.catalog.MovieId;
import dev.jpap.cinema_booking_cqrs.domain.catalog.ScreeningFormat;
import dev.jpap.cinema_booking_cqrs.domain.catalog.SeatLayout;
import dev.jpap.cinema_booking_cqrs.domain.event.ScreeningScheduled;
import dev.jpap.cinema_booking_cqrs.domain.exception.InvalidSeatQuantityException;
import dev.jpap.cinema_booking_cqrs.domain.exception.ScreeningAlreadyStartedException;
import dev.jpap.cinema_booking_cqrs.domain.exception.ScreeningNotInFutureException;
import dev.jpap.cinema_booking_cqrs.domain.exception.SeatAlreadyTakenException;
import dev.jpap.cinema_booking_cqrs.domain.exception.SeatNotInAuditoriumException;
import dev.jpap.cinema_booking_cqrs.domain.shared.AggregateRoot;
import dev.jpap.cinema_booking_cqrs.domain.shared.Money;

import java.time.Instant;
import java.util.Collection;
import java.util.Collections;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class Screening extends AggregateRoot {

	private static final int MINIMUM_SEATS_PER_PURCHASE = 1;
	private static final int MAXIMUM_SEATS_PER_PURCHASE = 10;

	private final ScreeningId id;
	private final MovieId movieId;
	private final Auditorium auditorium;
	private final Instant startsAt;
	private final ScreeningFormat screeningFormat;
	private final Money seatPrice;
	private final SortedSet<SeatCode> takenSeats;

	private Screening(
			ScreeningId id,
			MovieId movieId,
			Auditorium auditorium,
			Instant startsAt,
			ScreeningFormat screeningFormat,
			Money seatPrice,
			Collection<SeatCode> takenSeats) {
		this.id = id;
		this.movieId = movieId;
		this.auditorium = auditorium;
		this.startsAt = startsAt;
		this.screeningFormat = screeningFormat;
		this.seatPrice = seatPrice;
		this.takenSeats = new TreeSet<>(takenSeats);
	}

	public static Screening schedule(
			ScreeningId id, MovieId movieId, Auditorium auditorium, Instant startsAt, Instant currentTime) {
		if (!startsAt.isAfter(currentTime)) {
			throw new ScreeningNotInFutureException(startsAt);
		}
		ScreeningFormat screeningFormat = auditorium.screeningFormat();
		Screening screening = new Screening(
				id, movieId, auditorium, startsAt, screeningFormat, screeningFormat.basePrice(), Set.of());
		screening.registerEvent(new ScreeningScheduled(
				UUID.randomUUID(),
				currentTime,
				id,
				movieId,
				auditorium.id(),
				auditorium.cinemaComplexId(),
				startsAt,
				screeningFormat,
				screening.seatPrice));
		return screening;
	}

	public static Screening restore(
			ScreeningId id,
			MovieId movieId,
			Auditorium auditorium,
			Instant startsAt,
			ScreeningFormat screeningFormat,
			Money seatPrice,
			Collection<SeatCode> takenSeats) {
		return new Screening(id, movieId, auditorium, startsAt, screeningFormat, seatPrice, takenSeats);
	}

	public Money sellSeats(Set<SeatCode> requestedSeats, Instant currentTime) {
		verifySeatQuantity(requestedSeats);
		verifyNotStarted(currentTime);
		verifySeatsExistInAuditorium(requestedSeats);
		verifySeatsAreFree(requestedSeats);
		takenSeats.addAll(requestedSeats);
		return seatPrice.multipliedBy(requestedSeats.size());
	}

	public void releaseSeats(Set<SeatCode> releasedSeats) {
		takenSeats.removeAll(releasedSeats);
	}

	private void verifySeatQuantity(Set<SeatCode> requestedSeats) {
		int seatQuantity = requestedSeats.size();
		if (seatQuantity < MINIMUM_SEATS_PER_PURCHASE || seatQuantity > MAXIMUM_SEATS_PER_PURCHASE) {
			throw new InvalidSeatQuantityException(seatQuantity);
		}
	}

	private void verifyNotStarted(Instant currentTime) {
		if (!currentTime.isBefore(startsAt)) {
			throw new ScreeningAlreadyStartedException(id);
		}
	}

	private void verifySeatsExistInAuditorium(Set<SeatCode> requestedSeats) {
		SeatLayout seatLayout = auditorium.seatLayout();
		SortedSet<SeatCode> missingSeats = selectSeats(requestedSeats, seat -> !seatLayout.contains(seat));
		if (!missingSeats.isEmpty()) {
			throw new SeatNotInAuditoriumException(missingSeats);
		}
	}

	private void verifySeatsAreFree(Set<SeatCode> requestedSeats) {
		SortedSet<SeatCode> alreadyTakenSeats = selectSeats(requestedSeats, takenSeats::contains);
		if (!alreadyTakenSeats.isEmpty()) {
			throw new SeatAlreadyTakenException(alreadyTakenSeats);
		}
	}

	private static SortedSet<SeatCode> selectSeats(Set<SeatCode> seats, Predicate<SeatCode> condition) {
		return seats.stream().filter(condition).collect(Collectors.toCollection(TreeSet::new));
	}

	public ScreeningId id() {
		return id;
	}

	public MovieId movieId() {
		return movieId;
	}

	public AuditoriumId auditoriumId() {
		return auditorium.id();
	}

	public CinemaComplexId cinemaComplexId() {
		return auditorium.cinemaComplexId();
	}

	public Instant startsAt() {
		return startsAt;
	}

	public ScreeningFormat screeningFormat() {
		return screeningFormat;
	}

	public Money seatPrice() {
		return seatPrice;
	}

	public SortedSet<SeatCode> takenSeats() {
		return Collections.unmodifiableSortedSet(takenSeats);
	}

}

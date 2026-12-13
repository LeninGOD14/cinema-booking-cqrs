package dev.jpap.cinema_booking_cqrs.infrastructure.persistence;

import dev.jpap.cinema_booking_cqrs.domain.exception.AuditoriumAlreadyBookedException;
import dev.jpap.cinema_booking_cqrs.domain.exception.ConcurrentScreeningUpdateException;
import dev.jpap.cinema_booking_cqrs.domain.exception.ConflictingStateException;
import dev.jpap.cinema_booking_cqrs.domain.exception.SeatAlreadyTakenException;
import dev.jpap.cinema_booking_cqrs.domain.port.ScreeningRepository;
import dev.jpap.cinema_booking_cqrs.domain.screening.Screening;
import dev.jpap.cinema_booking_cqrs.domain.screening.ScreeningId;
import dev.jpap.cinema_booking_cqrs.domain.screening.SeatCode;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;

@Repository
class ScreeningPersistenceAdapter implements ScreeningRepository {

	private final ScreeningJpaRepository screeningJpaRepository;
	private final AuditoriumJpaRepository auditoriumJpaRepository;

	ScreeningPersistenceAdapter(
			ScreeningJpaRepository screeningJpaRepository,
			AuditoriumJpaRepository auditoriumJpaRepository) {
		this.screeningJpaRepository = screeningJpaRepository;
		this.auditoriumJpaRepository = auditoriumJpaRepository;
	}

	@Override
	public ScreeningId nextScreeningId() {
		return new ScreeningId(screeningJpaRepository.nextScreeningId());
	}

	@Override
	public Optional<Screening> findById(ScreeningId screeningId) {
		return screeningJpaRepository.findById(screeningId.value()).map(ScreeningPersistenceMapper::toDomain);
	}

	@Override
	public void save(Screening screening) {
		screeningJpaRepository.findById(screening.id().value()).ifPresentOrElse(
				storedScreening -> updateSoldSeats(storedScreening, screening),
				() -> insert(screening));
	}

	private void insert(Screening screening) {
		AuditoriumJpaEntity auditorium =
				auditoriumJpaRepository.getReferenceById(screening.auditoriumId().value());
		try {
			screeningJpaRepository.saveAndFlush(ScreeningPersistenceMapper.toNewEntity(screening, auditorium));
		} catch (DataIntegrityViolationException exception) {
			throw new AuditoriumAlreadyBookedException(screening.auditoriumId(), screening.startsAt());
		}
	}

	private void updateSoldSeats(ScreeningJpaEntity storedScreening, Screening screening) {
		Set<SeatCode> newlySoldSeats = new TreeSet<>(screening.takenSeats());
		newlySoldSeats.removeAll(SeatCodePersistenceMapper.toDomain(storedScreening.soldSeatCodes()));
		storedScreening.replaceSoldSeatCodes(SeatCodePersistenceMapper.toColumnTexts(screening.takenSeats()));
		try {
			screeningJpaRepository.flush();
		} catch (OptimisticLockingFailureException | DataIntegrityViolationException exception) {
			throw translateConflict(screening, newlySoldSeats);
		}
	}

	private ConflictingStateException translateConflict(Screening screening, Set<SeatCode> newlySoldSeats) {
		return newlySoldSeats.isEmpty()
				? new ConcurrentScreeningUpdateException(screening.id())
				: new SeatAlreadyTakenException(newlySoldSeats);
	}

}

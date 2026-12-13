package dev.jpap.cinema_booking_cqrs.infrastructure.persistence;

import dev.jpap.cinema_booking_cqrs.domain.catalog.ScreeningFormat;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "screening")
class ScreeningJpaEntity {

	@Id
	private Long id;
	private Long movieId;
	@ManyToOne(optional = false)
	@JoinColumn(name = "auditorium_id")
	private AuditoriumJpaEntity auditorium;
	private Instant startsAt;
	@Enumerated(EnumType.STRING)
	private ScreeningFormat screeningFormat;
	private BigDecimal seatPrice;
	@Version
	private Long version;
	@ElementCollection
	@CollectionTable(name = "screening_sold_seat", joinColumns = @JoinColumn(name = "screening_id"))
	@Column(name = "seat_code", nullable = false)
	private Set<String> soldSeatCodes = new HashSet<>();

	protected ScreeningJpaEntity() {
	}

	ScreeningJpaEntity(
			Long id,
			Long movieId,
			AuditoriumJpaEntity auditorium,
			Instant startsAt,
			ScreeningFormat screeningFormat,
			BigDecimal seatPrice) {
		this.id = id;
		this.movieId = movieId;
		this.auditorium = auditorium;
		this.startsAt = startsAt;
		this.screeningFormat = screeningFormat;
		this.seatPrice = seatPrice;
	}

	void replaceSoldSeatCodes(Set<String> updatedSeatCodes) {
		soldSeatCodes.retainAll(updatedSeatCodes);
		soldSeatCodes.addAll(updatedSeatCodes);
	}

	Long id() {
		return id;
	}

	Long movieId() {
		return movieId;
	}

	AuditoriumJpaEntity auditorium() {
		return auditorium;
	}

	Instant startsAt() {
		return startsAt;
	}

	ScreeningFormat screeningFormat() {
		return screeningFormat;
	}

	BigDecimal seatPrice() {
		return seatPrice;
	}

	Set<String> soldSeatCodes() {
		return soldSeatCodes;
	}

}

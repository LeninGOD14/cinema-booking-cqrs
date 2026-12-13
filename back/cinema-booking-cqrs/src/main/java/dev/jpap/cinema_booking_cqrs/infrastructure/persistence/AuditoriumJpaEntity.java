package dev.jpap.cinema_booking_cqrs.infrastructure.persistence;

import dev.jpap.cinema_booking_cqrs.domain.catalog.ScreeningFormat;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "auditorium")
class AuditoriumJpaEntity {

	@Id
	private Long id;
	private Long cinemaComplexId;
	private String name;
	@Enumerated(EnumType.STRING)
	private ScreeningFormat screeningFormat;
	private int rowCount;
	private int seatsPerRow;

	protected AuditoriumJpaEntity() {
	}

	Long id() {
		return id;
	}

	Long cinemaComplexId() {
		return cinemaComplexId;
	}

	String name() {
		return name;
	}

	ScreeningFormat screeningFormat() {
		return screeningFormat;
	}

	int rowCount() {
		return rowCount;
	}

	int seatsPerRow() {
		return seatsPerRow;
	}

}

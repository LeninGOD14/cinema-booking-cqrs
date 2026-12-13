package dev.jpap.cinema_booking_cqrs.infrastructure.persistence;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "movie")
class MovieJpaEntity {

	@Id
	private Long id;
	private String title;
	private int durationInMinutes;
	private String ageRating;
	private String[] genres;

	protected MovieJpaEntity() {
	}

	Long id() {
		return id;
	}

	String title() {
		return title;
	}

	int durationInMinutes() {
		return durationInMinutes;
	}

	String ageRating() {
		return ageRating;
	}

	String[] genres() {
		return genres;
	}

}

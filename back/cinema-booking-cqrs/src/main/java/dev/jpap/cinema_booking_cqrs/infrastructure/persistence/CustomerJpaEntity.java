package dev.jpap.cinema_booking_cqrs.infrastructure.persistence;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "customer")
class CustomerJpaEntity {

	@Id
	private Long id;
	private String fullName;

	protected CustomerJpaEntity() {
	}

	Long id() {
		return id;
	}

}

package dev.jpap.cinema_booking_cqrs.infrastructure.persistence;

import dev.jpap.cinema_booking_cqrs.domain.port.CustomerRepository;
import dev.jpap.cinema_booking_cqrs.domain.purchase.CustomerId;
import org.springframework.stereotype.Repository;

@Repository
class CustomerPersistenceAdapter implements CustomerRepository {

	private final CustomerJpaRepository customerJpaRepository;

	CustomerPersistenceAdapter(CustomerJpaRepository customerJpaRepository) {
		this.customerJpaRepository = customerJpaRepository;
	}

	@Override
	public boolean exists(CustomerId customerId) {
		return customerJpaRepository.existsById(customerId.value());
	}

}

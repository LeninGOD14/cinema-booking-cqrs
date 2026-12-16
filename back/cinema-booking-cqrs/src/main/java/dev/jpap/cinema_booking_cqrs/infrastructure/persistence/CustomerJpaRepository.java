package dev.jpap.cinema_booking_cqrs.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

interface CustomerJpaRepository extends JpaRepository<CustomerJpaEntity, Long> {
}

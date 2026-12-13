package dev.jpap.cinema_booking_cqrs.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

interface AuditoriumJpaRepository extends JpaRepository<AuditoriumJpaEntity, Long> {
}

package dev.jpap.cinema_booking_cqrs.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

interface ScreeningJpaRepository extends JpaRepository<ScreeningJpaEntity, Long> {

	@Query(value = "select nextval('screening_id_sequence')", nativeQuery = true)
	long nextScreeningId();

}

package dev.jpap.cinema_booking_cqrs.infrastructure.persistence;

import dev.jpap.cinema_booking_cqrs.domain.catalog.Auditorium;
import dev.jpap.cinema_booking_cqrs.domain.catalog.AuditoriumId;
import dev.jpap.cinema_booking_cqrs.domain.catalog.Movie;
import dev.jpap.cinema_booking_cqrs.domain.catalog.MovieId;
import dev.jpap.cinema_booking_cqrs.domain.port.CatalogRepository;
import dev.jpap.cinema_booking_cqrs.domain.purchase.CustomerId;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
class CatalogPersistenceAdapter implements CatalogRepository {

	private final AuditoriumJpaRepository auditoriumJpaRepository;
	private final MovieJpaRepository movieJpaRepository;
	private final CustomerJpaRepository customerJpaRepository;

	CatalogPersistenceAdapter(
			AuditoriumJpaRepository auditoriumJpaRepository,
			MovieJpaRepository movieJpaRepository,
			CustomerJpaRepository customerJpaRepository) {
		this.auditoriumJpaRepository = auditoriumJpaRepository;
		this.movieJpaRepository = movieJpaRepository;
		this.customerJpaRepository = customerJpaRepository;
	}

	@Override
	public Optional<Auditorium> findAuditorium(AuditoriumId auditoriumId) {
		return auditoriumJpaRepository.findById(auditoriumId.value()).map(CatalogPersistenceMapper::toDomain);
	}

	@Override
	public Optional<Movie> findMovie(MovieId movieId) {
		return movieJpaRepository.findById(movieId.value()).map(CatalogPersistenceMapper::toDomain);
	}

	@Override
	public boolean existsCustomer(CustomerId customerId) {
		return customerJpaRepository.existsById(customerId.value());
	}

	@Override
	public List<CustomerId> findCustomerIds() {
		return customerJpaRepository.findAll().stream()
				.map(customer -> new CustomerId(customer.id()))
				.toList();
	}

}

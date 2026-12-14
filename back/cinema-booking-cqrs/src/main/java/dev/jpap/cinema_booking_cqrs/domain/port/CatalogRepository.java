package dev.jpap.cinema_booking_cqrs.domain.port;

import dev.jpap.cinema_booking_cqrs.domain.catalog.Auditorium;
import dev.jpap.cinema_booking_cqrs.domain.catalog.AuditoriumId;
import dev.jpap.cinema_booking_cqrs.domain.catalog.Movie;
import dev.jpap.cinema_booking_cqrs.domain.catalog.MovieId;
import dev.jpap.cinema_booking_cqrs.domain.purchase.CustomerId;

import java.util.List;
import java.util.Optional;

public interface CatalogRepository {

	Optional<Auditorium> findAuditorium(AuditoriumId auditoriumId);

	Optional<Movie> findMovie(MovieId movieId);

	boolean existsCustomer(CustomerId customerId);

	List<CustomerId> findCustomerIds();

}

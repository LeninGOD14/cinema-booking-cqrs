package dev.jpap.cinema_booking_cqrs.application.projection;

public interface ReadModelStore {

	void replaceWith(ReadModelSnapshot snapshot);

	int countKeys();

	boolean containsScreening(long screeningId);

}

package dev.jpap.cinema_booking_cqrs.domain.catalog;

import dev.jpap.cinema_booking_cqrs.domain.screening.SeatCode;

public record SeatLayout(int rowCount, int seatsPerRow) {

	private static final int MAXIMUM_ROW_COUNT = 10;

	public SeatLayout {
		if (rowCount < 1 || rowCount > MAXIMUM_ROW_COUNT || seatsPerRow < 1) {
			throw new IllegalArgumentException("Seat layout must have between 1 and 10 rows with at least one seat each");
		}
	}

	public boolean contains(SeatCode seatCode) {
		int rowPosition = seatCode.row() - 'A';
		return rowPosition >= 0 && rowPosition < rowCount && seatCode.number() <= seatsPerRow;
	}

}

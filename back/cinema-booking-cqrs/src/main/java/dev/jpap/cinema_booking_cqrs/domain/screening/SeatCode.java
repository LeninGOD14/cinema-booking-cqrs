package dev.jpap.cinema_booking_cqrs.domain.screening;

import dev.jpap.cinema_booking_cqrs.domain.exception.InvalidSeatCodeException;

import java.util.Comparator;
import java.util.regex.Pattern;

public record SeatCode(char row, int number) implements Comparable<SeatCode> {

	private static final Pattern SEAT_CODE_PATTERN = Pattern.compile("[A-Z][1-9][0-9]?");
	private static final Comparator<SeatCode> ROW_THEN_NUMBER_ORDER =
			Comparator.comparing(SeatCode::row).thenComparing(SeatCode::number);

	public static SeatCode parse(String text) {
		if (!SEAT_CODE_PATTERN.matcher(text).matches()) {
			throw new InvalidSeatCodeException(text);
		}
		return new SeatCode(text.charAt(0), Integer.parseInt(text.substring(1)));
	}

	@Override
	public int compareTo(SeatCode otherSeatCode) {
		return ROW_THEN_NUMBER_ORDER.compare(this, otherSeatCode);
	}

	@Override
	public String toString() {
		return row + Integer.toString(number);
	}

}

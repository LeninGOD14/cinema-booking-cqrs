package dev.jpap.cinema_booking_cqrs.infrastructure.readmodel;

import java.math.BigDecimal;
import java.util.Map;

public record MovieRatingSummary(BigDecimal averageStars, int ratingCount) {

	private static final String AVERAGE_STARS_FIELD = "averageStars";
	private static final String RATING_COUNT_FIELD = "ratingCount";
	private static final MovieRatingSummary WITHOUT_RATINGS = new MovieRatingSummary(BigDecimal.ZERO, 0);

	static MovieRatingSummary fromFields(Map<String, String> fields) {
		return fields.isEmpty()
				? WITHOUT_RATINGS
				: new MovieRatingSummary(
						new BigDecimal(fields.get(AVERAGE_STARS_FIELD)),
						Integer.parseInt(fields.get(RATING_COUNT_FIELD)));
	}

	public Map<String, String> toFields() {
		return Map.of(
				AVERAGE_STARS_FIELD, averageStars.toPlainString(),
				RATING_COUNT_FIELD, Integer.toString(ratingCount));
	}
}

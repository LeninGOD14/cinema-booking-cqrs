package dev.jpap.cinema_booking_cqrs.domain.shared;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Currency;

public record Money(BigDecimal amount, Currency currency) {

	private static final Currency UNITED_STATES_DOLLAR = Currency.getInstance("USD");

	public Money {
		if (amount.signum() < 0) {
			throw new IllegalArgumentException("Money amount cannot be negative");
		}
		amount = amount.setScale(2, RoundingMode.HALF_UP);
	}

	public static Money usd(BigDecimal amount) {
		return new Money(amount, UNITED_STATES_DOLLAR);
	}

	public static Money usd(String amount) {
		return usd(new BigDecimal(amount));
	}

	public Money multipliedBy(int quantity) {
		return new Money(amount.multiply(BigDecimal.valueOf(quantity)), currency);
	}

}

package dev.jpap.cinema_booking_cqrs.domain.catalog;

import dev.jpap.cinema_booking_cqrs.domain.shared.Money;

public enum ScreeningFormat {

	STANDARD("5.50"),
	THREE_DIMENSIONAL("7.00"),
	IMAX("9.50"),
	VIP("12.00");

	private final Money basePrice;

	ScreeningFormat(String basePriceInUsd) {
		this.basePrice = Money.usd(basePriceInUsd);
	}

	public Money basePrice() {
		return basePrice;
	}

}

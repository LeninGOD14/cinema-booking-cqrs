package dev.jpap.cinema_booking_cqrs.application.correlation;

import org.slf4j.MDC;

import java.util.Objects;
import java.util.UUID;

public final class CorrelationContext {

	private static final String CORRELATION_ID_KEY = "correlationId";

	private CorrelationContext() {
	}

	public static void replaceWith(String correlationId) {
		MDC.put(CORRELATION_ID_KEY, correlationId);
	}

	public static String currentCorrelationId() {
		return Objects.requireNonNullElseGet(MDC.get(CORRELATION_ID_KEY), () -> UUID.randomUUID().toString());
	}

	public static void clear() {
		MDC.remove(CORRELATION_ID_KEY);
	}

}

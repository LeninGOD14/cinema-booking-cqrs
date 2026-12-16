package dev.jpap.cinema_booking_cqrs.domain.exception;

public abstract class BusinessRuleViolationException extends RuntimeException {

	private static final String EXCEPTION_SUFFIX = "Exception";

	protected BusinessRuleViolationException(String message) {
		super(message);
	}

	public String ruleName() {
		String className = getClass().getSimpleName();
		return className.substring(0, className.length() - EXCEPTION_SUFFIX.length());
	}

}

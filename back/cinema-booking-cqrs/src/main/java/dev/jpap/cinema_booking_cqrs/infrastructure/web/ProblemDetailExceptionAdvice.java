package dev.jpap.cinema_booking_cqrs.infrastructure.web;

import dev.jpap.cinema_booking_cqrs.domain.exception.BusinessRuleViolationException;
import dev.jpap.cinema_booking_cqrs.domain.exception.ConflictingStateException;
import dev.jpap.cinema_booking_cqrs.domain.exception.ResourceNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
class ProblemDetailExceptionAdvice extends ResponseEntityExceptionHandler {

	private static final Logger LOGGER = LoggerFactory.getLogger(ProblemDetailExceptionAdvice.class);

	@ExceptionHandler
	ProblemDetail describeBusinessRuleViolation(BusinessRuleViolationException exception) {
		ProblemDetail problemDetail =
				ProblemDetail.forStatusAndDetail(selectStatus(exception), exception.getMessage());
		problemDetail.setProperty("rule", exception.ruleName());
		return problemDetail;
	}

	@ExceptionHandler
	ProblemDetail describeUnexpectedFailure(Exception exception) {
		LOGGER.error("Unexpected failure", exception);
		return ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected failure");
	}

	private static HttpStatus selectStatus(BusinessRuleViolationException exception) {
		return switch (exception) {
			case ResourceNotFoundException resourceNotFound -> HttpStatus.NOT_FOUND;
			case ConflictingStateException conflictingState -> HttpStatus.CONFLICT;
			default -> HttpStatus.UNPROCESSABLE_CONTENT;
		};
	}

}

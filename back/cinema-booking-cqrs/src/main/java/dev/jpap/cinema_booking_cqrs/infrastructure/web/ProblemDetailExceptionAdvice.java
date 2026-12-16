package dev.jpap.cinema_booking_cqrs.infrastructure.web;

import dev.jpap.cinema_booking_cqrs.domain.exception.BusinessRuleViolationException;
import dev.jpap.cinema_booking_cqrs.domain.exception.NotFoundException;
import dev.jpap.cinema_booking_cqrs.domain.exception.SeatAlreadyTakenException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.OptimisticLockingFailureException;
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
		HttpStatus status = exception instanceof SeatAlreadyTakenException
				? HttpStatus.CONFLICT
				: HttpStatus.UNPROCESSABLE_CONTENT;
		ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(status, exception.getMessage());
		problemDetail.setProperty("rule", exception.ruleName());
		return problemDetail;
	}

	@ExceptionHandler
	ProblemDetail describeMissingResource(NotFoundException exception) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
	}

	@ExceptionHandler
	ProblemDetail describeInvalidArgument(IllegalArgumentException exception) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, exception.getMessage());
	}

	@ExceptionHandler
	ProblemDetail describeConcurrentUpdate(OptimisticLockingFailureException exception) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "The resource was updated concurrently");
	}

	@ExceptionHandler
	ProblemDetail describeUnexpectedFailure(Exception exception) {
		LOGGER.error("Unexpected failure", exception);
		return ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected failure");
	}

}

package dev.jpap.cinema_booking_cqrs.infrastructure.logging;

import dev.jpap.cinema_booking_cqrs.application.correlation.CorrelationContext;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Component
class HttpRequestLoggingFilter extends OncePerRequestFilter {

	private static final Logger HTTP_LOGGER = LoggerFactory.getLogger("cinema.HTTP");
	private static final String API_PATH_PREFIX = "/api/";

	@Override
	protected boolean shouldNotFilter(HttpServletRequest request) {
		return !request.getRequestURI().startsWith(API_PATH_PREFIX);
	}

	@Override
	protected void doFilterInternal(
			HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		long startedAtNanoseconds = System.nanoTime();
		CorrelationContext.replaceWith(UUID.randomUUID().toString());
		try {
			filterChain.doFilter(request, response);
		} finally {
			long elapsedMilliseconds = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startedAtNanoseconds);
			HTTP_LOGGER.info("{} {} {} total={}ms",
					request.getMethod(), request.getRequestURI(), response.getStatus(), elapsedMilliseconds);
			CorrelationContext.clear();
		}
	}

}

package dev.jpap.cinema_booking_cqrs.infrastructure.logging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

@Component
public class QueryExecutionLogger {

	private static final Logger QUERY_LOGGER = LoggerFactory.getLogger("cinema.QRY");

	public <View> View measure(String queryDescription, String readStoreName, Supplier<View> queryExecution) {
		long startedAtNanoseconds = System.nanoTime();
		View view = queryExecution.get();
		long elapsedMilliseconds = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startedAtNanoseconds);
		QUERY_LOGGER.info("{} {}={}ms", queryDescription, readStoreName, elapsedMilliseconds);
		return view;
	}

}

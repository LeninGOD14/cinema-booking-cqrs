package dev.jpap.cinema_booking_cqrs.application.command;

import dev.jpap.cinema_booking_cqrs.domain.exception.BusinessRuleViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

@Component
public class TransactionalCommandExecution {

	private static final Logger COMMAND_LOGGER = LoggerFactory.getLogger("cinema.CMD");

	private final TransactionTemplate transactionTemplate;

	public TransactionalCommandExecution(TransactionTemplate transactionTemplate) {
		this.transactionTemplate = transactionTemplate;
	}

	public void execute(String commandName, String commandParameters, Runnable commandSteps) {
		executeReturning(commandName, commandParameters, () -> {
			commandSteps.run();
			return null;
		});
	}

	public <Outcome> Outcome executeReturning(
			String commandName, String commandParameters, Supplier<Outcome> commandSteps) {
		long startedAtNanoseconds = System.nanoTime();
		try {
			return transactionTemplate.execute(transactionStatus -> {
				logCompletionAfterCommit(commandName, commandParameters, startedAtNanoseconds);
				return commandSteps.get();
			});
		} catch (BusinessRuleViolationException exception) {
			COMMAND_LOGGER.warn("{} rejected rule={} {}", commandName, exception.ruleName(), commandParameters);
			throw exception;
		}
	}

	private void logCompletionAfterCommit(String commandName, String commandParameters, long startedAtNanoseconds) {
		TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {

			@Override
			public int getOrder() {
				return Ordered.HIGHEST_PRECEDENCE;
			}

			@Override
			public void afterCommit() {
				long elapsedMilliseconds = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startedAtNanoseconds);
				COMMAND_LOGGER.info("{} {} postgres={}ms", commandName, commandParameters, elapsedMilliseconds);
			}

		});
	}

}

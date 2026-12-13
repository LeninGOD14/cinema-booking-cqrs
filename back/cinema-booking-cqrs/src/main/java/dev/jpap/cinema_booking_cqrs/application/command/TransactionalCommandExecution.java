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

@Component
public class TransactionalCommandExecution {

	private static final Logger COMMAND_LOGGER = LoggerFactory.getLogger("cinema.CMD");

	private final TransactionTemplate transactionTemplate;

	public TransactionalCommandExecution(TransactionTemplate transactionTemplate) {
		this.transactionTemplate = transactionTemplate;
	}

	public void execute(CommandLogDescription logDescription, Runnable commandSteps) {
		long startedAtNanoseconds = System.nanoTime();
		try {
			transactionTemplate.executeWithoutResult(transactionStatus -> {
				logCompletionAfterCommit(logDescription, startedAtNanoseconds);
				commandSteps.run();
			});
		} catch (BusinessRuleViolationException exception) {
			COMMAND_LOGGER.warn("{} rejected rule={} {}",
					logDescription.commandName(), exception.ruleName(), logDescription.parameters());
			throw exception;
		}
	}

	private void logCompletionAfterCommit(CommandLogDescription logDescription, long startedAtNanoseconds) {
		TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {

			@Override
			public int getOrder() {
				return Ordered.HIGHEST_PRECEDENCE;
			}

			@Override
			public void afterCommit() {
				long elapsedMilliseconds = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startedAtNanoseconds);
				COMMAND_LOGGER.info("{} postgres={}ms", logDescription.describeCompletion(), elapsedMilliseconds);
			}

		});
	}

}

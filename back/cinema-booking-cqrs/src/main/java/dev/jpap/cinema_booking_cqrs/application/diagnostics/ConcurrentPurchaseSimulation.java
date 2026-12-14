package dev.jpap.cinema_booking_cqrs.application.diagnostics;

import dev.jpap.cinema_booking_cqrs.application.command.PurchaseTicketsCommand;
import dev.jpap.cinema_booking_cqrs.application.command.PurchaseTicketsCommandHandler;
import dev.jpap.cinema_booking_cqrs.domain.exception.BusinessRuleViolationException;
import dev.jpap.cinema_booking_cqrs.domain.port.CatalogRepository;
import dev.jpap.cinema_booking_cqrs.domain.purchase.CustomerId;
import dev.jpap.cinema_booking_cqrs.domain.screening.ScreeningId;
import dev.jpap.cinema_booking_cqrs.domain.screening.SeatCode;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.IntStream;

@Component
public class ConcurrentPurchaseSimulation {

	private static final String CONFIRMED = "";

	private final PurchaseTicketsCommandHandler purchaseTicketsCommandHandler;
	private final CatalogRepository catalogRepository;

	public ConcurrentPurchaseSimulation(
			PurchaseTicketsCommandHandler purchaseTicketsCommandHandler, CatalogRepository catalogRepository) {
		this.purchaseTicketsCommandHandler = purchaseTicketsCommandHandler;
		this.catalogRepository = catalogRepository;
	}

	public ConcurrentPurchaseSummary purchaseConcurrently(
			ScreeningId screeningId, List<SeatCode> seats, int concurrentAttempts) {
		List<CustomerId> customerIds = catalogRepository.findCustomerIds();
		CountDownLatch startSignal = new CountDownLatch(1);
		Map<String, Integer> rejectionsByRule = new TreeMap<>();
		try (ExecutorService executorService = Executors.newThreadPerTaskExecutor(
				Thread.ofPlatform().name("simulation-", 1).factory())) {
			List<Future<String>> pendingAttempts = IntStream.range(0, concurrentAttempts)
					.mapToObj(attemptNumber -> new PurchaseTicketsCommand(
							screeningId, customerIds.get(attemptNumber % customerIds.size()), seats))
					.map(command -> executorService.submit(() -> {
						startSignal.await();
						return attemptPurchase(command);
					}))
					.toList();
			startSignal.countDown();
			pendingAttempts.stream()
					.map(ConcurrentPurchaseSimulation::awaitViolatedRule)
					.filter(violatedRule -> !violatedRule.equals(CONFIRMED))
					.forEach(violatedRule -> rejectionsByRule.merge(violatedRule, 1, Integer::sum));
		}
		int rejectedCount = rejectionsByRule.values().stream().mapToInt(Integer::intValue).sum();
		return new ConcurrentPurchaseSummary(concurrentAttempts - rejectedCount, rejectedCount, rejectionsByRule);
	}

	private String attemptPurchase(PurchaseTicketsCommand command) {
		try {
			purchaseTicketsCommandHandler.purchaseTickets(command);
			return CONFIRMED;
		} catch (BusinessRuleViolationException exception) {
			return exception.ruleName();
		}
	}

	private static String awaitViolatedRule(Future<String> pendingAttempt) {
		try {
			return pendingAttempt.get();
		} catch (InterruptedException exception) {
			Thread.currentThread().interrupt();
			throw new IllegalStateException("Simulation was interrupted", exception);
		} catch (ExecutionException exception) {
			throw new IllegalStateException("Purchase attempt failed unexpectedly", exception.getCause());
		}
	}

}

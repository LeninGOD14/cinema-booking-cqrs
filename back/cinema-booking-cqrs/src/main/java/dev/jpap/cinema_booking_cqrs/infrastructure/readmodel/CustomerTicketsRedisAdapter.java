package dev.jpap.cinema_booking_cqrs.infrastructure.readmodel;

import dev.jpap.cinema_booking_cqrs.application.query.CustomerTicketView;
import dev.jpap.cinema_booking_cqrs.application.query.CustomerTicketsQueryPort;
import dev.jpap.cinema_booking_cqrs.infrastructure.logging.QueryExecutionLogger;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.json.JsonMapper;

import java.util.Comparator;
import java.util.List;

@Repository
class CustomerTicketsRedisAdapter implements CustomerTicketsQueryPort {

	private final StringRedisTemplate stringRedisTemplate;
	private final JsonMapper jsonMapper;
	private final QueryExecutionLogger queryExecutionLogger;

	CustomerTicketsRedisAdapter(
			StringRedisTemplate stringRedisTemplate,
			JsonMapper jsonMapper,
			QueryExecutionLogger queryExecutionLogger) {
		this.stringRedisTemplate = stringRedisTemplate;
		this.jsonMapper = jsonMapper;
		this.queryExecutionLogger = queryExecutionLogger;
	}

	@Override
	public List<CustomerTicketView> findCustomerTickets(long customerId) {
		return queryExecutionLogger.measure(
				"CustomerTickets customer=" + customerId, "redis", () -> readTickets(customerId));
	}

	private List<CustomerTicketView> readTickets(long customerId) {
		return stringRedisTemplate.<String, String>opsForHash()
				.values(ReadModelKeys.customerTickets(customerId)).stream()
				.map(ticketJson -> jsonMapper.readValue(ticketJson, CustomerTicketView.class))
				.sorted(Comparator.comparing(CustomerTicketView::purchasedAt).reversed())
				.toList();
	}

}

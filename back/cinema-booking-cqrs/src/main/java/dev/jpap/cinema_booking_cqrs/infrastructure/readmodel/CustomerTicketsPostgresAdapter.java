package dev.jpap.cinema_booking_cqrs.infrastructure.readmodel;

import dev.jpap.cinema_booking_cqrs.application.query.CustomerTicketView;
import dev.jpap.cinema_booking_cqrs.application.query.CustomerTicketsQueryPort;
import dev.jpap.cinema_booking_cqrs.infrastructure.logging.QueryExecutionLogger;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

@Repository
class CustomerTicketsPostgresAdapter implements CustomerTicketsQueryPort {

	private static final String TICKETS_OF_CUSTOMER = """
			select ticket_purchase.id as ticket_purchase_id,
				   ticket_purchase.status,
				   movie.title as movie_title,
				   cinema_complex.name as cinema_complex_name,
				   auditorium.name as auditorium_name,
				   screening.screening_format,
				   screening.starts_at,
				   array(select seat_code
						 from ticket_purchase_seat
						 where ticket_purchase_seat.ticket_purchase_id = ticket_purchase.id
						 order by left(seat_code, 1), cast(substring(seat_code from 2) as integer)) as seat_codes,
				   ticket_purchase.total,
				   ticket_purchase.purchased_at
			from ticket_purchase
			join screening on screening.id = ticket_purchase.screening_id
			join movie on movie.id = screening.movie_id
			join auditorium on auditorium.id = screening.auditorium_id
			join cinema_complex on cinema_complex.id = auditorium.cinema_complex_id
			where ticket_purchase.customer_id = :customerId
			order by ticket_purchase.purchased_at desc
			""";

	private final JdbcClient jdbcClient;
	private final QueryExecutionLogger queryExecutionLogger;

	CustomerTicketsPostgresAdapter(JdbcClient jdbcClient, QueryExecutionLogger queryExecutionLogger) {
		this.jdbcClient = jdbcClient;
		this.queryExecutionLogger = queryExecutionLogger;
	}

	@Override
	public List<CustomerTicketView> findCustomerTickets(long customerId) {
		return queryExecutionLogger.measure(
				"CustomerTickets customer=" + customerId,
				"postgres",
				() -> jdbcClient.sql(TICKETS_OF_CUSTOMER)
						.param("customerId", customerId)
						.query(CustomerTicketsPostgresAdapter::readCustomerTicket)
						.list());
	}

	private static CustomerTicketView readCustomerTicket(ResultSet resultSet, int rowNumber) throws SQLException {
		return new CustomerTicketView(
				resultSet.getObject("ticket_purchase_id", UUID.class),
				resultSet.getString("status"),
				resultSet.getString("movie_title"),
				resultSet.getString("cinema_complex_name"),
				resultSet.getString("auditorium_name"),
				resultSet.getString("screening_format"),
				ResultSetColumns.readInstant(resultSet, "starts_at"),
				ResultSetColumns.readTexts(resultSet, "seat_codes"),
				resultSet.getBigDecimal("total"),
				ResultSetColumns.readInstant(resultSet, "purchased_at"));
	}

}

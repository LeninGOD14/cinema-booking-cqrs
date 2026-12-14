package dev.jpap.cinema_booking_cqrs.infrastructure.persistence;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.List;

final class ResultSetColumns {

	private ResultSetColumns() {
	}

	static Instant readInstant(ResultSet resultSet, String columnName) throws SQLException {
		return resultSet.getObject(columnName, OffsetDateTime.class).toInstant();
	}

	static List<String> readTexts(ResultSet resultSet, String columnName) throws SQLException {
		return List.of((String[]) resultSet.getArray(columnName).getArray());
	}

}

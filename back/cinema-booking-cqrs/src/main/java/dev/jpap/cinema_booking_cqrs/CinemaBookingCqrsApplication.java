package dev.jpap.cinema_booking_cqrs;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.kafka.autoconfigure.KafkaAutoConfiguration;

@SpringBootApplication(exclude = KafkaAutoConfiguration.class)
public class CinemaBookingCqrsApplication {

	public static void main(String[] args) {
		SpringApplication.run(CinemaBookingCqrsApplication.class, args);
	}

}

package dev.jpap.cinema_booking_cqrs.infrastructure.synchronization.eventual;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.kafka.autoconfigure.KafkaAutoConfiguration;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(name = "cinema.synchronization.mode", havingValue = "EVENTUAL")
@Import(KafkaAutoConfiguration.class)
class KafkaSynchronizationConfiguration {
}

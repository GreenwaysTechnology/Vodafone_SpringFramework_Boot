package com.vodafone.notification.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;
import tools.jackson.core.JacksonException;

@Configuration
public class KafkaConfig {

    /**
     * The same topic as in employee-service: whoever starts first creates it. Without this, Kafka would
     * create it with one partition, and the listener would notice the others only minutes later.
     */
    @Bean
    NewTopic employeeCreated() {
        return TopicBuilder.name("employee-created").partitions(3).build();
    }

    /**
     * When handling an event fails, for example because the database is down, try again every second
     * until it works. An event that is not valid JSON can never work, so it is logged and skipped.
     */
    @Bean
    DefaultErrorHandler kafkaErrorHandler() {
        DefaultErrorHandler handler = new DefaultErrorHandler(new FixedBackOff(1000, FixedBackOff.UNLIMITED_ATTEMPTS));
        handler.addNotRetryableExceptions(JacksonException.class);
        return handler;
    }
}

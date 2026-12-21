package com.vodafone.employee.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/** The topic this service writes to. It is created at start-up if it does not exist. */
@Configuration
public class KafkaTopics {

    @Bean
    NewTopic employeeCreated() {
        return TopicBuilder.name("employee-created").partitions(3).build();
    }
}

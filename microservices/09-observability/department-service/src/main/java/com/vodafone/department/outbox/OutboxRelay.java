package com.vodafone.department.outbox;

import org.apache.kafka.clients.producer.ProducerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;

/**
 * Carries events from the outbox table to Kafka. If Kafka is down, they stay in the table until it is back.
 * A crash between sending and marking means that an event is sent twice, so readers must cope with repeats.
 */
@Component
public class OutboxRelay {

    private static final Logger log = LoggerFactory.getLogger(OutboxRelay.class);

    private final OutboxRepository repository;
    private final KafkaTemplate<String, String> kafka;

    public OutboxRelay(OutboxRepository repository, KafkaTemplate<String, String> kafka) {
        this.repository = repository;
        this.kafka = kafka;
    }

    @Scheduled(fixedDelay = 1000)
    @Transactional
    public void sendWaitingEvents() {
        for (OutboxEvent event : repository.lockUnsent()) {
            try {
                kafka.send(toRecord(event)).join();    // wait for Kafka's OK
            } catch (RuntimeException e) {
                log.warn("Kafka does not answer, event {} stays in the outbox: {}", event.getId(), e.toString());
                return;     // keep the order: do not try the later ones first
            }
            event.markSent();
            log.info("Sent {} {}", event.getTopic(), event.getPayload());
        }
    }

    /** With the header "traceparent", the service that reads the event continues the trace of the request. */
    private static ProducerRecord<String, String> toRecord(OutboxEvent event) {
        ProducerRecord<String, String> record =
                new ProducerRecord<>(event.getTopic(), event.getKey(), event.getPayload());
        if (event.getTraceParent() != null) {
            record.headers().add("traceparent", event.getTraceParent().getBytes(StandardCharsets.UTF_8));
        }
        return record;
    }
}

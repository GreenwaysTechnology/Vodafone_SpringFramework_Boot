package com.vodafone.department.outbox;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

/** Business code hands its events to this class, never to Kafka. */
@Component
public class Outbox {

    private final OutboxRepository repository;
    private final JsonMapper json;

    public Outbox(OutboxRepository repository, JsonMapper json) {
        this.repository = repository;
        this.json = json;
    }

    /**
     * Stores the event in the caller's transaction: the change and its event are saved together, or neither is.
     * MANDATORY means that calling this without a transaction is an error.
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public void add(String topic, Object key, Object event) {
        repository.save(new OutboxEvent(topic, key.toString(), json.writeValueAsString(event)));
    }
}

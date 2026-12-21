package com.vodafone.department.outbox;

import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.binder.MeterBinder;
import org.springframework.stereotype.Component;

/** Publishes outbox_waiting. It is normally 0; a number that stays up means that events do not reach Kafka. */
@Component
public class OutboxMetrics implements MeterBinder {

    private final OutboxRepository repository;

    public OutboxMetrics(OutboxRepository repository) {
        this.repository = repository;
    }

    @Override
    public void bindTo(MeterRegistry registry) {
        Gauge.builder("outbox.waiting", repository, OutboxRepository::countBySentAtIsNull)
                .description("Events in the outbox that have not reached Kafka yet")
                .register(registry);
    }
}

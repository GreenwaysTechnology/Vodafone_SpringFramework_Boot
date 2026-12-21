package com.vodafone.department.outbox;

import io.micrometer.tracing.Span;
import io.micrometer.tracing.TraceContext;
import io.micrometer.tracing.Tracer;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

/** Business code hands its events to this class, never to Kafka. */
@Component
public class Outbox {

    private final OutboxRepository repository;
    private final JsonMapper json;
    private final Tracer tracer;

    public Outbox(OutboxRepository repository, JsonMapper json, Tracer tracer) {
        this.repository = repository;
        this.json = json;
        this.tracer = tracer;
    }

    /**
     * Stores the event in the caller's transaction: the change and its event are saved together, or neither is.
     * MANDATORY means that calling this without a transaction is an error.
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public void add(String topic, Object key, Object event) {
        repository.save(new OutboxEvent(topic, key.toString(), json.writeValueAsString(event), traceParent()));
    }

    /**
     * The relay sends the event later, on its own thread, when this request is long finished. So the trace has
     * to be stored too. This is the standard header "traceparent": version, trace id, span id, sampled or not.
     */
    private String traceParent() {
        Span span = tracer.currentSpan();
        if (span == null) {
            return null;
        }
        TraceContext trace = span.context();
        return "00-" + trace.traceId() + "-" + trace.spanId() + (Boolean.TRUE.equals(trace.sampled()) ? "-01" : "-00");
    }
}

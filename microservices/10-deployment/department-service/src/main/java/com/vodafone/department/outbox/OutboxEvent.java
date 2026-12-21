package com.vodafone.department.outbox;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

/** An event that has to reach Kafka. sentAt is empty until it has. */
@Entity
@Table(name = "outbox")
public class OutboxEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String topic;

    @Column(name = "event_key", nullable = false, length = 100)
    private String key;

    @Column(nullable = false, length = 4000)
    private String payload;

    /** The trace of the request that caused this event, or null. See Outbox. */
    @Column(name = "trace_parent", length = 55)
    private String traceParent;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "sent_at")
    private Instant sentAt;

    protected OutboxEvent() {
    }

    OutboxEvent(String topic, String key, String payload, String traceParent) {
        this.topic = topic;
        this.key = key;
        this.payload = payload;
        this.traceParent = traceParent;
        this.createdAt = Instant.now();
    }

    void markSent() { this.sentAt = Instant.now(); }

    public Long getId() { return id; }
    public String getTopic() { return topic; }
    public String getKey() { return key; }
    public String getPayload() { return payload; }
    public String getTraceParent() { return traceParent; }
}

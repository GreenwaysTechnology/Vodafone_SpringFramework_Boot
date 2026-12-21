package com.vodafone.department.outbox;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface OutboxRepository extends JpaRepository<OutboxEvent, Long> {

    /** Oldest first. FOR UPDATE makes a second instance of this service wait, so the order is kept. */
    @Query(value = "SELECT * FROM outbox WHERE sent_at IS NULL ORDER BY id LIMIT 50 FOR UPDATE", nativeQuery = true)
    List<OutboxEvent> lockUnsent();

    long countBySentAtIsNull();
}

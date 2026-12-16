package com.telvora.recharge.audit;

import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * The audit trail of ONE recharge (NFR: "full audit trail").
 * It holds state for a single transaction, so it must not be shared: prototype scope
 * gives a brand-new object every time the container is asked for one.
 */
@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class RechargeAuditTrail {

    private static final AtomicInteger SEQUENCE = new AtomicInteger();

    private final String auditId = "AUD-" + SEQUENCE.incrementAndGet();
    private final List<String> steps = new ArrayList<>();
    private String msisdn;
    private String planCode;

    public void start(String msisdn, String planCode) {
        this.msisdn = msisdn;
        this.planCode = planCode;
    }

    public void record(String step) {
        steps.add(step);
    }

    public void completed(String transactionId) {
        steps.add("COMPLETED " + transactionId);
        print();
    }

    public void rejected(String reason) {
        steps.add("REJECTED: " + reason);
        print();
    }

    public String getAuditId() {
        return auditId;
    }

    public List<String> getSteps() {
        return List.copyOf(steps);
    }

    private void print() {
        System.out.println("[audit " + auditId + "] " + msisdn + " " + planCode + " | " + String.join(" > ", steps));
    }

    /** Never printed: Spring creates prototypes but does not manage the end of their life. */
    @PreDestroy
    public void close() {
        System.out.println("[lifecycle] @PreDestroy RechargeAuditTrail " + auditId);
    }
}

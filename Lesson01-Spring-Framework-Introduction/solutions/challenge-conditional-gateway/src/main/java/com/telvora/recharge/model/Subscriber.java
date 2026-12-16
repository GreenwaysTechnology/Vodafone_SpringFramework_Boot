package com.telvora.recharge.model;

import java.time.LocalDate;

/**
 * A Telvora mobile subscriber, identified by MSISDN (the mobile number).
 */
public class Subscriber {

    private final String msisdn;
    private final String name;
    private final ConnectionType connectionType;
    private SubscriberStatus status;
    private String currentPlanCode;
    private LocalDate validTill;

    public Subscriber(String msisdn, String name, ConnectionType connectionType,
                      SubscriberStatus status, String currentPlanCode, LocalDate validTill) {
        this.msisdn = msisdn;
        this.name = name;
        this.connectionType = connectionType;
        this.status = status;
        this.currentPlanCode = currentPlanCode;
        this.validTill = validTill;
    }

    /** Applies a newly purchased plan to this subscriber. */
    public void activatePlan(String planCode, LocalDate newValidTill) {
        this.currentPlanCode = planCode;
        this.validTill = newValidTill;
    }

    public String getMsisdn() { return msisdn; }
    public String getName() { return name; }
    public ConnectionType getConnectionType() { return connectionType; }
    public SubscriberStatus getStatus() { return status; }
    public void setStatus(SubscriberStatus status) { this.status = status; }
    public String getCurrentPlanCode() { return currentPlanCode; }
    public LocalDate getValidTill() { return validTill; }

    @Override
    public String toString() {
        return "Subscriber[" + msisdn + ", " + name + ", " + connectionType + ", " + status
                + ", plan=" + currentPlanCode + ", validTill=" + validTill + "]";
    }
}

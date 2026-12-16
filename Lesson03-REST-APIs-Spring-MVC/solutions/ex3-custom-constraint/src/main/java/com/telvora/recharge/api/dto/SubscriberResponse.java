package com.telvora.recharge.api.dto;

import com.telvora.recharge.model.ConnectionType;
import com.telvora.recharge.model.Subscriber;
import com.telvora.recharge.model.SubscriberStatus;

import java.time.LocalDate;

/** Read model of a subscriber, as returned by GET /api/v1/subscribers/{msisdn}. */
public record SubscriberResponse(String msisdn,
                                 String name,
                                 ConnectionType connectionType,
                                 SubscriberStatus status,
                                 String currentPlanCode,
                                 LocalDate validTill) {

    public static SubscriberResponse from(Subscriber s) {
        return new SubscriberResponse(s.getMsisdn(), s.getName(), s.getConnectionType(), s.getStatus(),
                s.getCurrentPlanCode(), s.getValidTill());
    }
}

package com.telvora.recharge.model;

import java.time.Instant;

/**
 * A stored recharge: the receipt plus where and when it happened.
 * id is the number behind the transaction id (5001 -> RCH-5001).
 * invoiceEmail is optional: where the GST invoice should be sent.
 */
public record RechargeTransaction(long id,
                                  RechargeReceipt receipt,
                                  Channel channel,
                                  String invoiceEmail,
                                  Instant createdAt) {
}

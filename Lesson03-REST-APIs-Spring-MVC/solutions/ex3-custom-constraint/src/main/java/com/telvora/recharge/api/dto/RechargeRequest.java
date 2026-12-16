package com.telvora.recharge.api.dto;

import com.telvora.recharge.api.validation.KnownPlanCode;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * JSON body of POST /api/v1/recharges.
 * Exercise 3: @KnownPlanCode rejects unknown plans at validation time (400 with a field error)
 * instead of letting RechargeService reject them later (422).
 */
public record RechargeRequest(@NotBlank @Pattern(regexp = "[6-9]\\d{9}", message = "must be a 10-digit mobile number") String msisdn,
                              @NotBlank @KnownPlanCode String planCode,
                              @Email String invoiceEmail) {
}

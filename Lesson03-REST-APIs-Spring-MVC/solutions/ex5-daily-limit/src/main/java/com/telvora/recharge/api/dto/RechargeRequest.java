package com.telvora.recharge.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/** JSON body of POST /api/v1/recharges. invoiceEmail is optional (null is valid), but must be an e-mail if given. */
public record RechargeRequest(@NotBlank @Pattern(regexp = "[6-9]\\d{9}", message = "must be a 10-digit mobile number") String msisdn,
                              @NotBlank String planCode,
                              @Email String invoiceEmail) {
}

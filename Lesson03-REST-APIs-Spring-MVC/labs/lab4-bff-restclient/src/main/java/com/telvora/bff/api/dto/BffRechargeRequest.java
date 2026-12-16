package com.telvora.bff.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/** What the app sends. Validated here too: a bad request never costs an upstream call. */
public record BffRechargeRequest(@NotBlank @Pattern(regexp = "[6-9]\\d{9}", message = "must be a 10-digit mobile number") String msisdn,
                                 @NotBlank String planCode,
                                 @Email String invoiceEmail) {
}

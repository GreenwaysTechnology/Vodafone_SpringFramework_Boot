package com.vodafone.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** No role here: everyone who registers becomes an EMPLOYEE, so nobody can make themselves ADMIN. */
public record RegisterRequest(
        @NotBlank @Size(max = 50) String username,
        @NotBlank @Size(min = 8, max = 72) String password) {
}

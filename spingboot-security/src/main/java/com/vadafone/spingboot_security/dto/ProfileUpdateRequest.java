package com.vadafone.spingboot_security.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

/** All fields optional: only non-null fields are updated. */
public record ProfileUpdateRequest(
        @Size(max = 100) String fullName,
        @Email String email,
        @Size(max = 20) String phone,
        @Size(min = 6, max = 100) String password) {
}

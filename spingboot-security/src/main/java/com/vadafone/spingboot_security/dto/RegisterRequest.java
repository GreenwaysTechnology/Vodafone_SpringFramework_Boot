package com.vadafone.spingboot_security.dto;

import com.vadafone.spingboot_security.entity.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * role is optional. Anonymous callers always get EMPLOYEE;
 * only an authenticated ADMIN may register another ADMIN.
 */
public record RegisterRequest(
        @NotBlank @Size(min = 3, max = 50) String username,
        @NotBlank @Size(min = 6, max = 100) String password,
        @Size(max = 100) String fullName,
        @Email String email,
        Role role) {
}

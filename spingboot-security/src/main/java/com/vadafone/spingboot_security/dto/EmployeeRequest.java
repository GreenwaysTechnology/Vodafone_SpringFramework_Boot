package com.vadafone.spingboot_security.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record EmployeeRequest(
        @NotBlank @Size(max = 50) String firstName,
        @NotBlank @Size(max = 50) String lastName,
        @NotBlank @Email String email,
        @Size(max = 50) String department,
        @Size(max = 50) String designation,
        @PositiveOrZero BigDecimal salary,
        LocalDate joiningDate) {
}

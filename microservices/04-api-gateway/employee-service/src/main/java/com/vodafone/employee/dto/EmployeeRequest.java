package com.vodafone.employee.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record EmployeeRequest(
        @NotBlank @Size(max = 50) String firstName,
        @NotBlank @Size(max = 50) String lastName,
        @NotBlank @Email @Size(max = 120) String email,
        @Size(max = 50) String designation,
        @PositiveOrZero @Digits(integer = 10, fraction = 2) BigDecimal salary,
        LocalDate joiningDate,
        @NotNull @Positive Long departmentId) {
}

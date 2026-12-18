package com.vodafone.department.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DepartmentRequest(
        @NotBlank @Size(max = 50) String name,
        @Size(max = 100) String location) {
}

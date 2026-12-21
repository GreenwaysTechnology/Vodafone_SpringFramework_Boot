package com.vodafone.department.event;

import java.util.UUID;

/** The answer of employee-service. employees is the number of people who still work there. */
public record DepartmentDeletionDecided(UUID deletionId, Long departmentId, boolean approved, long employees) {
}

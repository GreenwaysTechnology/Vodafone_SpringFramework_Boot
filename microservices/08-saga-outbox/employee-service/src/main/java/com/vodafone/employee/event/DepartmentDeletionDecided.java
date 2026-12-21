package com.vodafone.employee.event;

import java.util.UUID;

/** Our answer. employees is the number of people who still work there. */
public record DepartmentDeletionDecided(UUID deletionId, Long departmentId, boolean approved, long employees) {
}

package com.vodafone.employee.event;

import java.util.UUID;

/** From department-service: may this department be deleted? */
public record DepartmentDeletionRequested(UUID deletionId, Long departmentId) {
}

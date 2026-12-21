package com.vodafone.department.event;

import java.util.UUID;

/** To employee-service: may this department be deleted? */
public record DepartmentDeletionRequested(UUID deletionId, Long departmentId) {
}

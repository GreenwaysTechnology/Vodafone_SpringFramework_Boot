package com.vodafone.employee.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

/** A decision this service has made. When approved, the department takes no new employees. */
@Entity
@Table(name = "department_deletions")
public class DepartmentDeletion {

    @Id
    @Column(name = "deletion_id")
    private UUID deletionId;

    @Column(name = "department_id", nullable = false)
    private Long departmentId;

    @Column(nullable = false)
    private boolean approved;

    protected DepartmentDeletion() {
    }

    public DepartmentDeletion(UUID deletionId, Long departmentId, boolean approved) {
        this.deletionId = deletionId;
        this.departmentId = departmentId;
        this.approved = approved;
    }

    public UUID getDeletionId() { return deletionId; }
    public Long getDepartmentId() { return departmentId; }
    public boolean isApproved() { return approved; }
}

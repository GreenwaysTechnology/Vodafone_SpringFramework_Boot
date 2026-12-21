package com.vodafone.department.dto;

import com.vodafone.department.entity.Department;
import com.vodafone.department.entity.DepartmentStatus;

/** note says why the last deletion was refused, if there was one. */
public record DepartmentResponse(Long id, String name, String location, DepartmentStatus status, String note) {

    public static DepartmentResponse from(Department d) {
        return new DepartmentResponse(d.getId(), d.getName(), d.getLocation(), d.getStatus(), d.getNote());
    }
}

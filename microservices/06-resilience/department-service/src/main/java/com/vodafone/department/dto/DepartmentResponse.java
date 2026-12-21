package com.vodafone.department.dto;

import com.vodafone.department.entity.Department;

public record DepartmentResponse(Long id, String name, String location) {

    public static DepartmentResponse from(Department d) {
        return new DepartmentResponse(d.getId(), d.getName(), d.getLocation());
    }
}

package com.vodafone.employee.event;

import com.vodafone.employee.entity.Employee;

import java.util.UUID;

/** A fact that other services may care about. The salary is left out on purpose: every reader would see it. */
public record EmployeeCreated(UUID eventId, Long employeeId, String firstName, String lastName,
                              String email, Long departmentId) {

    public static EmployeeCreated of(Employee e) {
        return new EmployeeCreated(UUID.randomUUID(), e.getId(), e.getFirstName(), e.getLastName(),
                e.getEmail(), e.getDepartmentId());
    }
}

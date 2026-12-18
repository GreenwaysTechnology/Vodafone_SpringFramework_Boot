package com.vodafone.employee.dto;

import com.vodafone.employee.entity.Employee;

import java.math.BigDecimal;
import java.time.LocalDate;

public record EmployeeResponse(Long id, String firstName, String lastName, String email,
                               String designation, BigDecimal salary, LocalDate joiningDate,
                               Long departmentId) {

    public static EmployeeResponse from(Employee e) {
        return new EmployeeResponse(e.getId(), e.getFirstName(), e.getLastName(), e.getEmail(),
                e.getDesignation(), e.getSalary(), e.getJoiningDate(), e.getDepartmentId());
    }
}

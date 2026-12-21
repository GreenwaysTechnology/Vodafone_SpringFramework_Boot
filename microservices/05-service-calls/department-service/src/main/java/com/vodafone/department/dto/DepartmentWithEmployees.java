package com.vodafone.department.dto;

import com.vodafone.department.client.Employee;

import java.util.List;

/** One department with its employees, who come from employee-service. */
public record DepartmentWithEmployees(DepartmentResponse department, List<Employee> employees) {
}

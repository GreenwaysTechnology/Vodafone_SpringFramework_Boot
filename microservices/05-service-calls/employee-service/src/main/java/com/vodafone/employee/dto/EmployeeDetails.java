package com.vodafone.employee.dto;

import com.vodafone.employee.client.Department;

/** One employee with the department, which comes from department-service. It is null if it was deleted. */
public record EmployeeDetails(EmployeeResponse employee, Department department) {
}

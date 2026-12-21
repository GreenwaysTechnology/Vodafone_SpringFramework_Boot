package com.vodafone.employee.dto;

import com.vodafone.employee.client.Department;

/**
 * One employee together with the department. When department is null, departmentAvailable tells why:
 * true means it does not exist, false means department-service could not be asked.
 */
public record EmployeeDetails(EmployeeResponse employee, Department department, boolean departmentAvailable) {
}

package com.vodafone.department.dto;

import com.vodafone.department.client.Employee;

import java.util.List;

/**
 * A department together with its people. When employee-service could not be asked, employees is null and
 * employeesAvailable is false. An empty list would be wrong: it says that nobody works there.
 */
public record DepartmentWithEmployees(DepartmentResponse department, List<Employee> employees,
                                      boolean employeesAvailable) {
}

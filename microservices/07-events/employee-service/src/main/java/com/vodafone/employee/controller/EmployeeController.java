package com.vodafone.employee.controller;

import com.vodafone.employee.client.DepartmentClient;
import com.vodafone.employee.dto.EmployeeDetails;
import com.vodafone.employee.dto.EmployeeRequest;
import com.vodafone.employee.dto.EmployeeResponse;
import com.vodafone.employee.exception.ServiceUnavailableException;
import com.vodafone.employee.exception.UnknownDepartmentException;
import com.vodafone.employee.service.EmployeeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    private final EmployeeService employeeService;
    private final DepartmentClient departments;

    public EmployeeController(EmployeeService employeeService, DepartmentClient departments) {
        this.employeeService = employeeService;
        this.departments = departments;
    }

    /** GET /api/employees or GET /api/employees?departmentId=1 */
    @GetMapping
    public List<EmployeeResponse> getAll(@RequestParam(required = false) Long departmentId) {
        return employeeService.findAll(departmentId);
    }

    @GetMapping("/{id}")
    public EmployeeResponse getById(@PathVariable Long id) {
        return employeeService.findById(id);
    }

    /** Combines data of two services. Without department-service, half an answer is better than none. */
    @GetMapping("/{id}/details")
    public EmployeeDetails getDetails(@PathVariable Long id) {
        EmployeeResponse employee = employeeService.findById(id);
        try {
            return new EmployeeDetails(employee, departments.findById(employee.departmentId()).orElse(null), true);
        } catch (ServiceUnavailableException e) {
            return new EmployeeDetails(employee, null, false);
        }
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EmployeeResponse create(@Valid @RequestBody EmployeeRequest request) {
        requireDepartment(request.departmentId());
        return employeeService.create(request);
    }

    @PutMapping("/{id}")
    public EmployeeResponse update(@PathVariable Long id, @Valid @RequestBody EmployeeRequest request) {
        // Ask only when the department changes: other updates then work without department-service.
        if (!request.departmentId().equals(employeeService.findById(id).departmentId())) {
            requireDepartment(request.departmentId());
        }
        return employeeService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        employeeService.delete(id);
    }

    /** No fallback here: saving an unchecked department would be a guess, so the client gets a 503. */
    private void requireDepartment(Long departmentId) {
        departments.findById(departmentId).orElseThrow(() -> new UnknownDepartmentException(departmentId));
    }
}

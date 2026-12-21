package com.vodafone.department.controller;

import com.vodafone.department.client.EmployeeClient;
import com.vodafone.department.dto.DepartmentRequest;
import com.vodafone.department.dto.DepartmentResponse;
import com.vodafone.department.dto.DepartmentWithEmployees;
import com.vodafone.department.service.DepartmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/departments")
public class DepartmentController {

    private final DepartmentService departmentService;
    private final EmployeeClient employees;

    public DepartmentController(DepartmentService departmentService, EmployeeClient employees) {
        this.departmentService = departmentService;
        this.employees = employees;
    }

    @GetMapping
    public List<DepartmentResponse> getAll() {
        return departmentService.findAll();
    }

    @GetMapping("/{id}")
    public DepartmentResponse getById(@PathVariable Long id) {
        return departmentService.findById(id);
    }

    /** The call in the other direction: department-service asks employee-service. */
    @GetMapping("/{id}/employees")
    public DepartmentWithEmployees getWithEmployees(@PathVariable Long id) {
        return new DepartmentWithEmployees(departmentService.findById(id), employees.findByDepartment(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DepartmentResponse create(@Valid @RequestBody DepartmentRequest request) {
        return departmentService.create(request);
    }

    @PutMapping("/{id}")
    public DepartmentResponse update(@PathVariable Long id, @Valid @RequestBody DepartmentRequest request) {
        return departmentService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        departmentService.delete(id);
    }
}

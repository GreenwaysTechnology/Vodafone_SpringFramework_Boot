package com.vadafone.spingboot_security.service;

import com.vadafone.spingboot_security.dto.EmployeeRequest;
import com.vadafone.spingboot_security.dto.EmployeeResponse;
import com.vadafone.spingboot_security.entity.Employee;
import com.vadafone.spingboot_security.exception.DuplicateResourceException;
import com.vadafone.spingboot_security.exception.ResourceNotFoundException;
import com.vadafone.spingboot_security.repository.EmployeeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class EmployeeService {

    private final EmployeeRepository repository;

    public EmployeeService(EmployeeRepository repository) {
        this.repository = repository;
    }

    public List<EmployeeResponse> findAll() {
        return repository.findAll().stream().map(EmployeeResponse::from).toList();
    }

    public EmployeeResponse findById(Long id) {
        return EmployeeResponse.from(get(id));
    }

    @Transactional
    public EmployeeResponse create(EmployeeRequest req) {
        if (repository.existsByEmail(req.email())) {
            throw new DuplicateResourceException("Employee email already exists: " + req.email());
        }
        Employee e = new Employee();
        apply(e, req);
        return EmployeeResponse.from(repository.save(e));
    }

    @Transactional
    public EmployeeResponse update(Long id, EmployeeRequest req) {
        Employee e = get(id);
        if (repository.existsByEmailAndIdNot(req.email(), id)) {
            throw new DuplicateResourceException("Employee email already exists: " + req.email());
        }
        apply(e, req);
        return EmployeeResponse.from(e);
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(get(id));
    }

    private Employee get(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id " + id));
    }

    private static void apply(Employee e, EmployeeRequest r) {
        e.setFirstName(r.firstName());
        e.setLastName(r.lastName());
        e.setEmail(r.email());
        e.setDepartment(r.department());
        e.setDesignation(r.designation());
        e.setSalary(r.salary());
        e.setJoiningDate(r.joiningDate());
    }
}

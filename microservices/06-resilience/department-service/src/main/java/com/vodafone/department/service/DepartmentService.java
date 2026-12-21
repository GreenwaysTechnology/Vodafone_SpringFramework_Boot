package com.vodafone.department.service;

import com.vodafone.department.dto.DepartmentRequest;
import com.vodafone.department.dto.DepartmentResponse;
import com.vodafone.department.entity.Department;
import com.vodafone.department.exception.DuplicateResourceException;
import com.vodafone.department.exception.ResourceNotFoundException;
import com.vodafone.department.repository.DepartmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class DepartmentService {

    private final DepartmentRepository repository;

    public DepartmentService(DepartmentRepository repository) {
        this.repository = repository;
    }

    public List<DepartmentResponse> findAll() {
        return repository.findAll().stream().map(DepartmentResponse::from).toList();
    }

    public DepartmentResponse findById(Long id) {
        return DepartmentResponse.from(get(id));
    }

    @Transactional
    public DepartmentResponse create(DepartmentRequest request) {
        if (repository.existsByName(request.name())) {
            throw new DuplicateResourceException("Department already exists: " + request.name());
        }
        Department department = new Department();
        apply(department, request);
        return DepartmentResponse.from(repository.save(department));
    }

    @Transactional
    public DepartmentResponse update(Long id, DepartmentRequest request) {
        Department department = get(id);
        if (repository.existsByNameAndIdNot(request.name(), id)) {
            throw new DuplicateResourceException("Department already exists: " + request.name());
        }
        apply(department, request);
        return DepartmentResponse.from(department);
    }

    /** Employees may still refer to this id: this service cannot see them (solved in a later step). */
    @Transactional
    public void delete(Long id) {
        repository.delete(get(id));
    }

    private Department get(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with id " + id));
    }

    private static void apply(Department department, DepartmentRequest request) {
        department.setName(request.name());
        department.setLocation(request.location());
    }
}

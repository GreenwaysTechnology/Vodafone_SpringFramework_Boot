package com.vodafone.department.service;

import com.vodafone.department.dto.DepartmentRequest;
import com.vodafone.department.dto.DepartmentResponse;
import com.vodafone.department.entity.Department;
import com.vodafone.department.entity.DepartmentStatus;
import com.vodafone.department.event.DepartmentDeletionDecided;
import com.vodafone.department.event.DepartmentDeletionRequested;
import com.vodafone.department.exception.DuplicateResourceException;
import com.vodafone.department.exception.ResourceNotFoundException;
import com.vodafone.department.outbox.Outbox;
import com.vodafone.department.repository.DepartmentRepository;
import io.micrometer.core.instrument.MeterRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class DepartmentService {

    private static final Logger log = LoggerFactory.getLogger(DepartmentService.class);

    private final DepartmentRepository repository;
    private final Outbox outbox;
    private final MeterRegistry metrics;

    public DepartmentService(DepartmentRepository repository, Outbox outbox, MeterRegistry metrics) {
        this.repository = repository;
        this.outbox = outbox;
        this.metrics = metrics;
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

    /**
     * Saga "delete a department", step 1: mark it and ask employee-service, in one transaction.
     * Asking again while the first request is still running changes nothing.
     */
    @Transactional
    public DepartmentResponse requestDeletion(Long id) {
        Department department = get(id);
        if (department.getStatus() == DepartmentStatus.ACTIVE) {
            UUID deletionId = UUID.randomUUID();
            department.startDeletion(deletionId);
            outbox.add("department-deletion-requested", id, new DepartmentDeletionRequested(deletionId, id));
        }
        return DepartmentResponse.from(department);
    }

    /** Step 3: the answer is here. Delete, or undo step 1. Step 2 is in employee-service. */
    @Transactional
    public void finishDeletion(DepartmentDeletionDecided decision) {
        Department department = repository.findById(decision.departmentId()).orElse(null);
        if (department == null || !decision.deletionId().equals(department.getDeletionId())) {
            log.info("Deletion {} is already finished, ignored", decision.deletionId());
            return;
        }
        if (decision.approved()) {
            repository.delete(department);
            countDeletion("deleted");
            log.info("Department {} deleted", department.getId());
        } else {
            countDeletion("refused");
            department.cancelDeletion("Not deleted: employees still working here: " + decision.employees());
            log.info("Department {} stays, employees={}", department.getId(), decision.employees());
        }
    }

    /** A number about the business, not about the computer: how did our sagas end? */
    private void countDeletion(String result) {
        metrics.counter("department.deletions", "result", result).increment();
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

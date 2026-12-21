package com.vodafone.employee.service;

import com.vodafone.employee.entity.DepartmentDeletion;
import com.vodafone.employee.event.DepartmentDeletionDecided;
import com.vodafone.employee.event.DepartmentDeletionRequested;
import com.vodafone.employee.outbox.Outbox;
import com.vodafone.employee.repository.DepartmentDeletionRepository;
import com.vodafone.employee.repository.EmployeeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Step 2 of the saga "delete a department". Steps 1 and 3 are in department-service, DepartmentService. */
@Service
public class DepartmentDeletionService {

    private static final Logger log = LoggerFactory.getLogger(DepartmentDeletionService.class);

    private final EmployeeRepository employees;
    private final DepartmentDeletionRepository deletions;
    private final Outbox outbox;

    public DepartmentDeletionService(EmployeeRepository employees, DepartmentDeletionRepository deletions,
                                     Outbox outbox) {
        this.employees = employees;
        this.deletions = deletions;
        this.outbox = outbox;
    }

    /** The decision and the answer to department-service are saved in one transaction. */
    @Transactional
    public void decide(DepartmentDeletionRequested request) {
        Long departmentId = request.departmentId();
        deletions.lockDepartment(departmentId);
        if (deletions.existsById(request.deletionId())) {
            log.info("Deletion {} was decided before, ignored", request.deletionId());
            return;
        }
        long count = employees.countByDepartmentId(departmentId);
        boolean approved = count == 0;
        deletions.save(new DepartmentDeletion(request.deletionId(), departmentId, approved));
        outbox.add("department-deletion-decided", departmentId,
                new DepartmentDeletionDecided(request.deletionId(), departmentId, approved, count));
        log.info("Deletion of department {}: approved={}, employees={}", departmentId, approved, count);
    }
}

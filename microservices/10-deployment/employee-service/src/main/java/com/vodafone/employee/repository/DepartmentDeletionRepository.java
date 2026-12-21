package com.vodafone.employee.repository;

import com.vodafone.employee.entity.DepartmentDeletion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.UUID;

public interface DepartmentDeletionRepository extends JpaRepository<DepartmentDeletion, UUID> {

    boolean existsByDepartmentIdAndApprovedTrue(Long departmentId);

    /**
     * Only one transaction at a time gets past this line for the same department; the lock ends with the
     * transaction. So nobody can join a department between counting its employees and approving the deletion.
     */
    @Query(value = "SELECT 1 FROM pg_advisory_xact_lock(:departmentId)", nativeQuery = true)
    Integer lockDepartment(Long departmentId);
}

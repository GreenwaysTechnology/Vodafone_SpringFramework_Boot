package com.vodafone.employee.service;

import com.vodafone.employee.dto.EmployeeRequest;
import com.vodafone.employee.dto.EmployeeResponse;
import com.vodafone.employee.entity.Employee;
import com.vodafone.employee.event.EmployeeCreated;
import com.vodafone.employee.exception.DuplicateResourceException;
import com.vodafone.employee.exception.ResourceNotFoundException;
import com.vodafone.employee.exception.UnknownDepartmentException;
import com.vodafone.employee.outbox.Outbox;
import com.vodafone.employee.repository.DepartmentDeletionRepository;
import com.vodafone.employee.repository.EmployeeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class EmployeeService {

    private final EmployeeRepository repository;
    private final DepartmentDeletionRepository deletions;
    private final Outbox outbox;

    public EmployeeService(EmployeeRepository repository, DepartmentDeletionRepository deletions, Outbox outbox) {
        this.repository = repository;
        this.deletions = deletions;
        this.outbox = outbox;
    }

    /** All employees, or only those of one department when departmentId is given. */
    public List<EmployeeResponse> findAll(Long departmentId) {
        List<Employee> employees = departmentId == null
                ? repository.findAll()
                : repository.findByDepartmentId(departmentId);
        return employees.stream().map(EmployeeResponse::from).toList();
    }

    public EmployeeResponse findById(Long id) {
        return EmployeeResponse.from(get(id));
    }

    /** The controller has already checked departmentId, so no database transaction is open during that call. */
    @Transactional
    public EmployeeResponse create(EmployeeRequest request) {
        if (repository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("Employee email already exists: " + request.email());
        }
        requireOpenDepartment(request.departmentId());
        Employee employee = new Employee();
        apply(employee, request);
        repository.save(employee);
        outbox.add("employee-created", employee.getId(), EmployeeCreated.of(employee));
        return EmployeeResponse.from(employee);
    }

    @Transactional
    public EmployeeResponse update(Long id, EmployeeRequest request) {
        Employee employee = get(id);
        if (repository.existsByEmailAndIdNot(request.email(), id)) {
            throw new DuplicateResourceException("Employee email already exists: " + request.email());
        }
        if (!request.departmentId().equals(employee.getDepartmentId())) {
            requireOpenDepartment(request.departmentId());
        }
        apply(employee, request);
        return EmployeeResponse.from(employee);
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(get(id));
    }

    /**
     * department-service may still show a department whose deletion we have just approved, so its answer in
     * the controller is not enough. The lock is explained in the repository.
     */
    private void requireOpenDepartment(Long departmentId) {
        deletions.lockDepartment(departmentId);
        if (deletions.existsByDepartmentIdAndApprovedTrue(departmentId)) {
            throw new UnknownDepartmentException(departmentId);
        }
    }

    private Employee get(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id " + id));
    }

    private static void apply(Employee employee, EmployeeRequest request) {
        employee.setFirstName(request.firstName());
        employee.setLastName(request.lastName());
        employee.setEmail(request.email());
        employee.setDesignation(request.designation());
        employee.setSalary(request.salary());
        employee.setJoiningDate(request.joiningDate());
        employee.setDepartmentId(request.departmentId());
    }
}

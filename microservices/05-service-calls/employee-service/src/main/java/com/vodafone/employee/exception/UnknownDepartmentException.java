package com.vodafone.employee.exception;

public class UnknownDepartmentException extends RuntimeException {

    public UnknownDepartmentException(Long departmentId) {
        super("Department does not exist: " + departmentId);
    }
}

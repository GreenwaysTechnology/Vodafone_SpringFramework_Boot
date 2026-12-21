package com.vodafone.department.client;

/** Our own view of an employee. The salary is in the answer too, but this service has no use for it. */
public record Employee(Long id, String firstName, String lastName, String email, String designation) {
}

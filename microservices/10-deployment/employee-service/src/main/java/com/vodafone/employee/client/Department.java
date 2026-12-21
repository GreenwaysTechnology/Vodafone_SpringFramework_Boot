package com.vodafone.employee.client;

/** Our own view of a department: only what this service needs. Other fields in the answer are ignored. */
public record Department(Long id, String name, String location) {
}

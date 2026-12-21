package com.vodafone.notification.event;

import java.util.UUID;

/** Our own copy of the event: only the fields this service uses. Others in the message are ignored. */
public record EmployeeCreated(UUID eventId, String firstName, String email) {
}

package com.pms.event;

import com.pms.domain.TerminationReason;

import java.time.LocalDate;

/** Personelin işten ayrılışı kaydedildiğinde yayınlanır. */
public record EmployeeTerminatedEvent(Long employeeId, String fullName, String email,
                                      LocalDate terminationDate, TerminationReason reason) {
}

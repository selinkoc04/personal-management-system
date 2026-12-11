package com.pms.event;

import java.time.LocalDate;

/** Yeni personel kaydı oluşturulduğunda yayınlanır. */
public record EmployeeHiredEvent(Long employeeId, String fullName, String email, LocalDate hireDate) {
}

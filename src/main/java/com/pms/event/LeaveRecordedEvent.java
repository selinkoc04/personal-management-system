package com.pms.event;

import com.pms.domain.LeaveType;

import java.time.LocalDate;

/** Yeni izin kaydı oluşturulduğunda yayınlanır. */
public record LeaveRecordedEvent(Long leaveId, String fullName, String email, LeaveType leaveType,
                                 LocalDate startDate, LocalDate endDate, int dayCount) {
}

package com.pms.web.api.dto;

import com.pms.domain.LeaveRecord;

import java.time.LocalDate;

public record LeaveResponse(Long id, Long employeeId, String employeeName, String leaveType,
                            LocalDate startDate, LocalDate endDate, int dayCount, String status, String description) {

    public static LeaveResponse from(LeaveRecord l) {
        return new LeaveResponse(l.getId(), l.getEmployee().getId(), l.getEmployee().getFullName(),
                l.getLeaveType().name(), l.getStartDate(), l.getEndDate(), l.getDayCount(),
                l.getStatus().name(), l.getDescription());
    }
}

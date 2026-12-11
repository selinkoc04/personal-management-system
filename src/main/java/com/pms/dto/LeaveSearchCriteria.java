package com.pms.dto;

import com.pms.domain.LeaveStatus;
import com.pms.domain.LeaveType;

public record LeaveSearchCriteria(String keyword, Long departmentId, LeaveType leaveType, LeaveStatus status, Integer year) {
}

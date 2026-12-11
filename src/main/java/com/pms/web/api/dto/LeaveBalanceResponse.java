package com.pms.web.api.dto;

import com.pms.dto.LeaveBalance;

public record LeaveBalanceResponse(int year, int seniorityYears, int entitlement, int used, int remaining) {

    public static LeaveBalanceResponse from(LeaveBalance b) {
        return new LeaveBalanceResponse(b.year(), b.seniorityYears(), b.entitlement(), b.used(), b.remaining());
    }
}

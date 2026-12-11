package com.pms.dto;

import com.pms.domain.Employee;
import com.pms.domain.LeaveRecord;

import java.util.List;
import java.util.Map;

/** Ana sayfa (dashboard) verileri. Map'ler grafiklerde etiket -> değer olarak kullanılır. */
public record DashboardStats(
        long activeEmployeeCount,
        long departmentCount,
        long onLeaveTodayCount,
        long terminationsThisYear,
        long hiresThisYear,
        Map<String, Long> employeesByDepartment,
        Map<String, Long> leaveDaysByType,
        List<String> monthLabels,
        List<Long> monthlyHires,
        List<Long> monthlyTerminations,
        List<LeaveRecord> onLeaveToday,
        List<Employee> upcomingBirthdays) {
}

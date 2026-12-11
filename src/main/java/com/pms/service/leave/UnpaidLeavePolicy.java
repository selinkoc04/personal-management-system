package com.pms.service.leave;

import com.pms.domain.Employee;
import com.pms.domain.LeaveType;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/** Ücretsiz izin: takvim günü olarak hesaplanır, bakiye kontrolü yoktur. */
@Component
public class UnpaidLeavePolicy implements LeavePolicy {

    private final WorkingDayCalculator dayCalculator;

    public UnpaidLeavePolicy(WorkingDayCalculator dayCalculator) {
        this.dayCalculator = dayCalculator;
    }

    @Override
    public LeaveType leaveType() {
        return LeaveType.UNPAID;
    }

    @Override
    public int calculateDays(LocalDate startDate, LocalDate endDate) {
        return dayCalculator.calendarDaysBetween(startDate, endDate);
    }

    @Override
    public void validate(Employee employee, LocalDate startDate, LocalDate endDate, int dayCount) {
        // Ücretsiz izin için ek kural yok
    }

    @Override
    public String ruleDescription() {
        return "Takvim günü olarak hesaplanır. Yıllık izin bakiyesinden düşülmez.";
    }
}

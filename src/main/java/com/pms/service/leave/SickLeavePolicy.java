package com.pms.service.leave;

import com.pms.domain.Employee;
import com.pms.domain.LeaveType;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/** Hastalık izni (sağlık raporu): takvim günü olarak hesaplanır, üst sınırı yoktur. */
@Component
public class SickLeavePolicy implements LeavePolicy {

    private final WorkingDayCalculator dayCalculator;

    public SickLeavePolicy(WorkingDayCalculator dayCalculator) {
        this.dayCalculator = dayCalculator;
    }

    @Override
    public LeaveType leaveType() {
        return LeaveType.SICK;
    }

    @Override
    public int calculateDays(LocalDate startDate, LocalDate endDate) {
        return dayCalculator.calendarDaysBetween(startDate, endDate);
    }

    @Override
    public void validate(Employee employee, LocalDate startDate, LocalDate endDate, int dayCount) {
        // Rapor süresi doktor tarafından belirlendiği için ek kural yok
    }

    @Override
    public String ruleDescription() {
        return "Takvim günü olarak hesaplanır. Sağlık raporu süresi kadar girilir.";
    }
}

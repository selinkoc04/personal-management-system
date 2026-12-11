package com.pms.service.leave;

import com.pms.config.PmsProperties;
import com.pms.domain.Employee;
import com.pms.domain.LeaveStatus;
import com.pms.domain.LeaveType;
import com.pms.exception.BusinessException;
import com.pms.repository.LeaveRecordRepository;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/** Mazeret izni: iş günü olarak hesaplanır, yıllık üst sınırı application.yml'den gelir. */
@Component
public class ExcuseLeavePolicy implements LeavePolicy {

    private final WorkingDayCalculator dayCalculator;
    private final LeaveRecordRepository leaveRecordRepository;
    private final PmsProperties properties;

    public ExcuseLeavePolicy(WorkingDayCalculator dayCalculator, LeaveRecordRepository leaveRecordRepository,
                             PmsProperties properties) {
        this.dayCalculator = dayCalculator;
        this.leaveRecordRepository = leaveRecordRepository;
        this.properties = properties;
    }

    @Override
    public LeaveType leaveType() {
        return LeaveType.EXCUSE;
    }

    @Override
    public int calculateDays(LocalDate startDate, LocalDate endDate) {
        return dayCalculator.workingDaysBetween(startDate, endDate);
    }

    @Override
    public void validate(Employee employee, LocalDate startDate, LocalDate endDate, int dayCount) {
        int year = startDate.getYear();
        long used = leaveRecordRepository.sumDays(employee.getId(), LeaveType.EXCUSE, LeaveStatus.ACTIVE,
                LocalDate.of(year, 1, 1), LocalDate.of(year, 12, 31));
        int max = properties.leave().excuseMaxDaysPerYear();
        if (used + dayCount > max) {
            throw new BusinessException("Yıllık mazeret izni sınırı (" + max + " gün) aşılıyor. Bu yıl kullanılan: "
                    + used + " gün.");
        }
    }

    @Override
    public String ruleDescription() {
        return "İş günü olarak hesaplanır. Yılda en fazla " + properties.leave().excuseMaxDaysPerYear() + " gün.";
    }
}

package com.pms.service.leave;

import com.pms.config.PmsProperties;
import com.pms.domain.Employee;
import com.pms.domain.Gender;
import com.pms.domain.LeaveType;
import com.pms.exception.BusinessException;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/** Doğum izni: sadece kadın personel, takvim günü, en fazla yapılandırılan süre (varsayılan 112 gün). */
@Component
public class MaternityLeavePolicy implements LeavePolicy {

    private final WorkingDayCalculator dayCalculator;
    private final PmsProperties properties;

    public MaternityLeavePolicy(WorkingDayCalculator dayCalculator, PmsProperties properties) {
        this.dayCalculator = dayCalculator;
        this.properties = properties;
    }

    @Override
    public LeaveType leaveType() {
        return LeaveType.MATERNITY;
    }

    @Override
    public int calculateDays(LocalDate startDate, LocalDate endDate) {
        return dayCalculator.calendarDaysBetween(startDate, endDate);
    }

    @Override
    public void validate(Employee employee, LocalDate startDate, LocalDate endDate, int dayCount) {
        if (employee.getGender() != Gender.FEMALE) {
            throw new BusinessException("Doğum izni sadece kadın personel için girilebilir.");
        }
        int max = properties.leave().maternityDays();
        if (dayCount > max) {
            throw new BusinessException("Doğum izni en fazla " + max + " gün olabilir.");
        }
    }

    @Override
    public String ruleDescription() {
        return "Kadın personel için, takvim günü olarak en fazla " + properties.leave().maternityDays() + " gün.";
    }
}

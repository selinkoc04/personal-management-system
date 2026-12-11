package com.pms.service.leave;

import com.pms.domain.Employee;
import com.pms.domain.Gender;
import com.pms.domain.LeaveType;
import com.pms.exception.BusinessException;

import java.time.LocalDate;

/**
 * Olay başına sabit süreli izinler (evlilik, babalık, vefat).
 *
 * <p>Bu sınıfta {@code @Component} YOKTUR. Aynı sınıftan farklı ayarlarla üç ayrı bean
 * gerektiği için örnekler {@link LeavePolicyConfig} içinde {@code @Bean} metotlarıyla oluşturulur.
 */
public class FixedEntitlementLeavePolicy implements LeavePolicy {

    private final LeaveType leaveType;
    private final int maxDays;
    private final Gender requiredGender;
    private final WorkingDayCalculator dayCalculator;

    public FixedEntitlementLeavePolicy(LeaveType leaveType, int maxDays, Gender requiredGender,
                                       WorkingDayCalculator dayCalculator) {
        this.leaveType = leaveType;
        this.maxDays = maxDays;
        this.requiredGender = requiredGender;
        this.dayCalculator = dayCalculator;
    }

    @Override
    public LeaveType leaveType() {
        return leaveType;
    }

    @Override
    public int calculateDays(LocalDate startDate, LocalDate endDate) {
        return dayCalculator.workingDaysBetween(startDate, endDate);
    }

    @Override
    public void validate(Employee employee, LocalDate startDate, LocalDate endDate, int dayCount) {
        if (requiredGender != null && employee.getGender() != requiredGender) {
            throw new BusinessException(leaveType.getLabel() + " sadece " + requiredGender.getLabel().toLowerCase()
                    + " personel için girilebilir.");
        }
        if (dayCount > maxDays) {
            throw new BusinessException(leaveType.getLabel() + " en fazla " + maxDays + " iş günü olabilir.");
        }
    }

    @Override
    public String ruleDescription() {
        return "İş günü olarak hesaplanır. Olay başına en fazla " + maxDays + " gün"
                + (requiredGender != null ? " (" + requiredGender.getLabel().toLowerCase() + " personel)." : ".");
    }
}

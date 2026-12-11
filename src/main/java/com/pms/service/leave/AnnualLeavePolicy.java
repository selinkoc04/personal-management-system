package com.pms.service.leave;

import com.pms.domain.Employee;
import com.pms.domain.LeaveType;
import com.pms.dto.LeaveBalance;
import com.pms.exception.BusinessException;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/** Yıllık izin: iş günü olarak hesaplanır, kıdeme bağlı bakiyeyi aşamaz. */
@Component
public class AnnualLeavePolicy implements LeavePolicy {

    private final WorkingDayCalculator dayCalculator;
    private final LeaveBalanceCalculator balanceCalculator;

    public AnnualLeavePolicy(WorkingDayCalculator dayCalculator, LeaveBalanceCalculator balanceCalculator) {
        this.dayCalculator = dayCalculator;
        this.balanceCalculator = balanceCalculator;
    }

    @Override
    public LeaveType leaveType() {
        return LeaveType.ANNUAL;
    }

    @Override
    public int calculateDays(LocalDate startDate, LocalDate endDate) {
        return dayCalculator.workingDaysBetween(startDate, endDate);
    }

    @Override
    public void validate(Employee employee, LocalDate startDate, LocalDate endDate, int dayCount) {
        if (startDate.getYear() != endDate.getYear()) {
            throw new BusinessException("Yıllık izin yıl sonunu aşamaz; lütfen iki ayrı kayıt olarak giriniz.");
        }
        LeaveBalance balance = balanceCalculator.calculate(employee, startDate.getYear());
        if (balance.entitlement() == 0) {
            throw new BusinessException("Personel henüz 1 yıllık kıdemi doldurmadığı için yıllık izin hakkı bulunmuyor.");
        }
        if (dayCount > balance.remaining()) {
            throw new BusinessException("Yetersiz yıllık izin bakiyesi. Talep: " + dayCount
                    + " gün, kalan: " + balance.remaining() + " gün.");
        }
    }

    @Override
    public String ruleDescription() {
        return "İş günü olarak hesaplanır. Kıdeme göre yıllık hak edişi (14/20/26 gün) aşamaz.";
    }
}

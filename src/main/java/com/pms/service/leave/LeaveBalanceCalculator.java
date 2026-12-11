package com.pms.service.leave;

import com.pms.config.PmsProperties;
import com.pms.domain.Employee;
import com.pms.domain.LeaveStatus;
import com.pms.domain.LeaveType;
import com.pms.dto.LeaveBalance;
import com.pms.repository.LeaveRecordRepository;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDate;

/**
 * Yıllık izin bakiyesini hesaplar. Hem {@link AnnualLeavePolicy} (bakiye kontrolü)
 * hem de LeaveService (ekranda gösterim) tarafından kullanılır; aynı bean iki yere enjekte edilir.
 *
 * <p>Kurallar: Hak, seçilen yıl içindeki (veya bugünkü) kıdeme göre application.yml'deki
 * kademelerden belirlenir. Kullanılmayan izin sonraki yıla devretmez (basitleştirme).
 */
@Component
public class LeaveBalanceCalculator {

    private final LeaveRecordRepository leaveRecordRepository;
    private final PmsProperties properties;
    private final Clock clock;

    public LeaveBalanceCalculator(LeaveRecordRepository leaveRecordRepository, PmsProperties properties, Clock clock) {
        this.leaveRecordRepository = leaveRecordRepository;
        this.properties = properties;
        this.clock = clock;
    }

    public LeaveBalance calculate(Employee employee, int year) {
        LocalDate today = LocalDate.now(clock);
        LocalDate yearEnd = LocalDate.of(year, 12, 31);
        // Geçmiş yıllar için yıl sonundaki, bu yıl ve sonrası için bugünkü kıdem esas alınır
        LocalDate referenceDate = yearEnd.isBefore(today) ? yearEnd : today;
        int seniority = employee.getSeniorityYears(referenceDate);
        int entitlement = properties.leave().annualEntitlementFor(seniority);
        long used = leaveRecordRepository.sumDays(employee.getId(), LeaveType.ANNUAL, LeaveStatus.ACTIVE,
                LocalDate.of(year, 1, 1), yearEnd);
        return new LeaveBalance(year, seniority, entitlement, (int) used);
    }
}

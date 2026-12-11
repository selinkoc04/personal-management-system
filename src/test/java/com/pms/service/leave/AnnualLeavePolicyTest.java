package com.pms.service.leave;

import com.pms.domain.Employee;
import com.pms.dto.LeaveBalance;
import com.pms.exception.BusinessException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * DI'ın test kolaylığına örnek: AnnualLeavePolicy'nin bağımlılıkları constructor'dan geldiği için
 * Spring container'ı başlatmadan, gerçek bir WorkingDayCalculator ve sahte (mock) bir
 * LeaveBalanceCalculator ile test edilebilir.
 */
class AnnualLeavePolicyTest {

    private LeaveBalanceCalculator balanceCalculator;
    private AnnualLeavePolicy policy;
    private final Employee employee = new Employee();

    @BeforeEach
    void setUp() {
        balanceCalculator = mock(LeaveBalanceCalculator.class);
        policy = new AnnualLeavePolicy(new WorkingDayCalculator(), balanceCalculator);
    }

    @Test
    void countsOnlyWorkingDays() {
        // 14.12.2026 Pazartesi - 20.12.2026 Pazar: 5 iş günü
        assertThat(policy.calculateDays(LocalDate.of(2026, 12, 14), LocalDate.of(2026, 12, 20))).isEqualTo(5);
    }

    @Test
    void rejectsWhenBalanceIsInsufficient() {
        when(balanceCalculator.calculate(employee, 2026)).thenReturn(new LeaveBalance(2026, 3, 14, 12));

        assertThatThrownBy(() -> policy.validate(employee, LocalDate.of(2026, 12, 14), LocalDate.of(2026, 12, 18), 5))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Yetersiz yıllık izin bakiyesi");
    }

    @Test
    void rejectsEmployeesWithoutOneYearOfService() {
        when(balanceCalculator.calculate(employee, 2026)).thenReturn(new LeaveBalance(2026, 0, 0, 0));

        assertThatThrownBy(() -> policy.validate(employee, LocalDate.of(2026, 12, 14), LocalDate.of(2026, 12, 14), 1))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("1 yıllık kıdemi");
    }

    @Test
    void acceptsWhenBalanceIsEnough() {
        when(balanceCalculator.calculate(employee, 2026)).thenReturn(new LeaveBalance(2026, 6, 20, 10));

        assertThatCode(() -> policy.validate(employee, LocalDate.of(2026, 12, 14), LocalDate.of(2026, 12, 18), 5))
                .doesNotThrowAnyException();
    }

    @Test
    void rejectsLeaveCrossingYearEnd() {
        assertThatThrownBy(() -> policy.validate(employee, LocalDate.of(2026, 12, 30), LocalDate.of(2027, 1, 2), 3))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("yıl sonunu");
    }
}

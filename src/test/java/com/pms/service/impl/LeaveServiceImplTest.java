package com.pms.service.impl;

import com.pms.domain.Employee;
import com.pms.domain.EmploymentStatus;
import com.pms.domain.LeaveRecord;
import com.pms.domain.LeaveStatus;
import com.pms.domain.LeaveType;
import com.pms.dto.LeaveForm;
import com.pms.event.EntityChangedEvent;
import com.pms.event.LeaveRecordedEvent;
import com.pms.exception.BusinessException;
import com.pms.repository.EmployeeRepository;
import com.pms.repository.LeaveRecordRepository;
import com.pms.service.leave.LeaveBalanceCalculator;
import com.pms.service.leave.LeavePolicy;
import com.pms.service.leave.LeavePolicyRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * DI + Mockito: {@code @InjectMocks}, LeaveServiceImpl'i constructor'ına {@code @Mock} nesnelerini
 * vererek oluşturur. Veritabanı veya Spring container'ı gerekmez; sadece servisin kendi mantığı test edilir.
 */
@ExtendWith(MockitoExtension.class)
class LeaveServiceImplTest {

    private static final LocalDate START = LocalDate.of(2026, 12, 14);
    private static final LocalDate END = LocalDate.of(2026, 12, 16);

    @Mock
    private LeaveRecordRepository leaveRecordRepository;
    @Mock
    private EmployeeRepository employeeRepository;
    @Mock
    private LeavePolicyRegistry policyRegistry;
    @Mock
    private LeaveBalanceCalculator balanceCalculator;
    @Mock
    private ApplicationEventPublisher eventPublisher;
    @Mock
    private LeavePolicy annualPolicy;

    @InjectMocks
    private LeaveServiceImpl leaveService;

    private Employee employee;

    @BeforeEach
    void setUp() {
        employee = new Employee();
        employee.setId(1L);
        employee.setFirstName("Ayşe");
        employee.setLastName("Yılmaz");
        employee.setEmail("ayse@ornek.com");
        employee.setHireDate(LocalDate.of(2020, 1, 1));
        employee.setStatus(EmploymentStatus.ACTIVE);
    }

    @Test
    void createDelegatesRulesToPolicyAndPublishesEvents() {
        when(employeeRepository.findWithDetailsByIdAndDeletedFalse(1L)).thenReturn(Optional.of(employee));
        when(policyRegistry.get(LeaveType.ANNUAL)).thenReturn(annualPolicy);
        when(annualPolicy.calculateDays(START, END)).thenReturn(3);
        when(leaveRecordRepository.save(any(LeaveRecord.class))).thenAnswer(inv -> inv.getArgument(0));

        LeaveRecord saved = leaveService.create(new LeaveForm(1L, LeaveType.ANNUAL, START, END, "Tatil"));

        assertThat(saved.getDayCount()).isEqualTo(3);
        assertThat(saved.getStatus()).isEqualTo(LeaveStatus.ACTIVE);
        verify(annualPolicy).validate(employee, START, END, 3);
        verify(eventPublisher).publishEvent(any(EntityChangedEvent.class));
        verify(eventPublisher).publishEvent(any(LeaveRecordedEvent.class));
    }

    @Test
    void rejectsOverlappingLeave() {
        when(employeeRepository.findWithDetailsByIdAndDeletedFalse(1L)).thenReturn(Optional.of(employee));
        when(leaveRecordRepository.existsOverlapping(1L, LeaveStatus.ACTIVE, START, END)).thenReturn(true);

        assertThatThrownBy(() -> leaveService.create(new LeaveForm(1L, LeaveType.ANNUAL, START, END, null)))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("çakışan");
        verify(leaveRecordRepository, never()).save(any());
    }

    @Test
    void rejectsLeaveForTerminatedEmployee() {
        employee.setStatus(EmploymentStatus.TERMINATED);
        when(employeeRepository.findWithDetailsByIdAndDeletedFalse(1L)).thenReturn(Optional.of(employee));

        assertThatThrownBy(() -> leaveService.create(new LeaveForm(1L, LeaveType.ANNUAL, START, END, null)))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Ayrılmış");
    }

    @Test
    void rejectsEndDateBeforeStartDate() {
        when(employeeRepository.findWithDetailsByIdAndDeletedFalse(1L)).thenReturn(Optional.of(employee));

        assertThatThrownBy(() -> leaveService.create(new LeaveForm(1L, LeaveType.SICK, END, START, null)))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Bitiş tarihi");
        verify(eventPublisher, never()).publishEvent(any(Object.class));
    }
}

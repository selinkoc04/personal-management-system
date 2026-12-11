package com.pms.service.impl;

import com.pms.domain.AssignmentChangeType;
import com.pms.domain.AssignmentHistory;
import com.pms.domain.Department;
import com.pms.domain.Employee;
import com.pms.domain.Gender;
import com.pms.domain.Position;
import com.pms.dto.EmployeeForm;
import com.pms.event.EmployeeHiredEvent;
import com.pms.exception.BusinessException;
import com.pms.repository.AssignmentHistoryRepository;
import com.pms.repository.DepartmentRepository;
import com.pms.repository.EmployeeRepository;
import com.pms.repository.PositionRepository;
import com.pms.service.EmployeeNumberGenerator;
import com.pms.service.mapper.EmployeeMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.context.ApplicationEventPublisher;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Bu testte servis, Spring olmadan elle "new" ile oluşturulur ve bağımlılıklar constructor'dan
 * verilir. Constructor injection'ın en somut faydası budur: sınıf, framework'e bağımlı olmadan
 * kullanılabilir ve test edilebilir. Sicil numarası üretici gibi bağımlılıklar istenen
 * davranışla değiştirilebilir.
 */
class EmployeeServiceImplTest {

    private EmployeeRepository employeeRepository;
    private DepartmentRepository departmentRepository;
    private PositionRepository positionRepository;
    private AssignmentHistoryRepository historyRepository;
    private ApplicationEventPublisher eventPublisher;
    private EmployeeServiceImpl service;

    private Department department;
    private Position position;

    @BeforeEach
    void setUp() {
        employeeRepository = mock(EmployeeRepository.class);
        departmentRepository = mock(DepartmentRepository.class);
        positionRepository = mock(PositionRepository.class);
        historyRepository = mock(AssignmentHistoryRepository.class);
        eventPublisher = mock(ApplicationEventPublisher.class);
        EmployeeNumberGenerator fixedNumberGenerator = hireDate -> "TEST-0001"; // lambda ile sahte implementasyon

        service = new EmployeeServiceImpl(employeeRepository, departmentRepository, positionRepository,
                historyRepository, fixedNumberGenerator, new EmployeeMapper(), eventPublisher);

        department = new Department();
        department.setId(10L);
        department.setName("Yazılım");
        position = new Position();
        position.setId(20L);
        position.setTitle("Geliştirici");
        position.setMinSalary(new BigDecimal("40000"));
        position.setMaxSalary(new BigDecimal("80000"));
        when(departmentRepository.findById(10L)).thenReturn(Optional.of(department));
        when(positionRepository.findById(20L)).thenReturn(Optional.of(position));
        when(employeeRepository.save(any(Employee.class))).thenAnswer(inv -> {
            Employee e = inv.getArgument(0);
            e.setId(1L);
            return e;
        });
    }

    @Test
    void createAssignsNumberWritesHireHistoryAndPublishesEvent() {
        Employee saved = service.create(validForm(new BigDecimal("50000")));

        assertThat(saved.getEmployeeNumber()).isEqualTo("TEST-0001");
        assertThat(saved.getEmail()).isEqualTo("ali.veli@ornek.com");

        ArgumentCaptor<AssignmentHistory> history = ArgumentCaptor.forClass(AssignmentHistory.class);
        verify(historyRepository).save(history.capture());
        assertThat(history.getValue().getChangeType()).isEqualTo(AssignmentChangeType.HIRE);
        assertThat(history.getValue().getStartDate()).isEqualTo(LocalDate.of(2026, 1, 5));

        verify(eventPublisher).publishEvent(any(EmployeeHiredEvent.class));
    }

    @Test
    void rejectsSalaryOutsidePositionRange() {
        assertThatThrownBy(() -> service.create(validForm(new BigDecimal("100000"))))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("maaş aralığında");
        verify(employeeRepository, never()).save(any());
    }

    @Test
    void rejectsDuplicateNationalId() {
        when(employeeRepository.existsByNationalId("10000000146")).thenReturn(true);

        assertThatThrownBy(() -> service.create(validForm(new BigDecimal("50000"))))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("T.C. Kimlik No");
    }

    @Test
    void rejectsPassiveDepartment() {
        department.setActive(false);

        assertThatThrownBy(() -> service.create(validForm(new BigDecimal("50000"))))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Pasif departman");
    }

    private EmployeeForm validForm(BigDecimal salary) {
        EmployeeForm form = new EmployeeForm();
        form.setFirstName("Ali");
        form.setLastName("Veli");
        form.setNationalId("10000000146");
        form.setBirthDate(LocalDate.of(1995, 5, 5));
        form.setGender(Gender.MALE);
        form.setEmail("Ali.Veli@ornek.com");
        form.setHireDate(LocalDate.of(2026, 1, 5));
        form.setDepartmentId(10L);
        form.setPositionId(20L);
        form.setSalary(salary);
        return form;
    }
}

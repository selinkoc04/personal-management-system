package com.pms.service.impl;

import com.pms.domain.AuditAction;
import com.pms.domain.Employee;
import com.pms.domain.LeaveRecord;
import com.pms.domain.LeaveStatus;
import com.pms.domain.LeaveType;
import com.pms.dto.LeaveBalance;
import com.pms.dto.LeaveForm;
import com.pms.dto.LeaveSearchCriteria;
import com.pms.event.EntityChangedEvent;
import com.pms.event.LeaveRecordedEvent;
import com.pms.exception.BusinessException;
import com.pms.exception.NotFoundException;
import com.pms.repository.EmployeeRepository;
import com.pms.repository.LeaveRecordRepository;
import com.pms.service.LeaveService;
import com.pms.service.leave.LeaveBalanceCalculator;
import com.pms.service.leave.LeavePolicy;
import com.pms.service.leave.LeavePolicyRegistry;
import com.pms.service.spec.LeaveSpecifications;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * İzin işlemleri. İzin türüne özgü hiçbir kural burada yazılmaz; ilgili {@link LeavePolicy}
 * stratejisi {@link LeavePolicyRegistry}'den alınır ve ona devredilir.
 */
@Service
@Transactional(readOnly = true)
public class LeaveServiceImpl implements LeaveService {

    private static final String ENTITY = "İzin";
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    private final LeaveRecordRepository leaveRecordRepository;
    private final EmployeeRepository employeeRepository;
    private final LeavePolicyRegistry policyRegistry;
    private final LeaveBalanceCalculator balanceCalculator;
    private final ApplicationEventPublisher eventPublisher;

    public LeaveServiceImpl(LeaveRecordRepository leaveRecordRepository,
                            EmployeeRepository employeeRepository,
                            LeavePolicyRegistry policyRegistry,
                            LeaveBalanceCalculator balanceCalculator,
                            ApplicationEventPublisher eventPublisher) {
        this.leaveRecordRepository = leaveRecordRepository;
        this.employeeRepository = employeeRepository;
        this.policyRegistry = policyRegistry;
        this.balanceCalculator = balanceCalculator;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public Page<LeaveRecord> search(LeaveSearchCriteria criteria, Pageable pageable) {
        return leaveRecordRepository.findAll(LeaveSpecifications.matching(criteria), pageable);
    }

    @Override
    @Transactional
    public LeaveRecord create(LeaveForm form) {
        Employee employee = employeeRepository.findWithDetailsByIdAndDeletedFalse(form.getEmployeeId())
                .orElseThrow(() -> NotFoundException.of("Personel", form.getEmployeeId()));
        LocalDate start = form.getStartDate();
        LocalDate end = form.getEndDate();

        // Tüm izin türleri için ortak kurallar
        if (!employee.isActive()) {
            throw new BusinessException("Ayrılmış personel için izin girilemez.");
        }
        if (end.isBefore(start)) {
            throw new BusinessException("Bitiş tarihi başlangıç tarihinden önce olamaz.");
        }
        if (start.isBefore(employee.getHireDate())) {
            throw new BusinessException("İzin, işe giriş tarihinden önce başlayamaz.");
        }
        if (leaveRecordRepository.existsOverlapping(employee.getId(), LeaveStatus.ACTIVE, start, end)) {
            throw new BusinessException("Bu tarihlerle çakışan başka bir izin kaydı var.");
        }

        // İzin türüne özgü kurallar: strateji nesnesine devredilir
        LeavePolicy policy = policyRegistry.get(form.getLeaveType());
        int days = policy.calculateDays(start, end);
        if (days <= 0) {
            throw new BusinessException("Seçilen tarih aralığında iş günü bulunmuyor.");
        }
        policy.validate(employee, start, end, days);

        LeaveRecord leave = new LeaveRecord();
        leave.setEmployee(employee);
        leave.setLeaveType(form.getLeaveType());
        leave.setStartDate(start);
        leave.setEndDate(end);
        leave.setDayCount(days);
        leave.setDescription(form.getDescription());
        leave.setStatus(LeaveStatus.ACTIVE);
        LeaveRecord saved = leaveRecordRepository.save(leave);

        eventPublisher.publishEvent(new EntityChangedEvent(ENTITY, saved.getId(), AuditAction.CREATE,
                String.format("%s için %s - %s arası %d gün %s girildi", employee.getFullName(),
                        start.format(DATE), end.format(DATE), days, form.getLeaveType().getLabel())));
        eventPublisher.publishEvent(new LeaveRecordedEvent(saved.getId(), employee.getFullName(), employee.getEmail(),
                saved.getLeaveType(), start, end, days));
        return saved;
    }

    @Override
    @Transactional
    public void cancel(Long id) {
        LeaveRecord leave = leaveRecordRepository.findWithEmployeeById(id)
                .orElseThrow(() -> NotFoundException.of(ENTITY, id));
        if (leave.getStatus() == LeaveStatus.CANCELLED) {
            throw new BusinessException("Bu izin zaten iptal edilmiş.");
        }
        leave.setStatus(LeaveStatus.CANCELLED);
        eventPublisher.publishEvent(new EntityChangedEvent(ENTITY, id, AuditAction.STATUS_CHANGE,
                leave.getEmployee().getFullName() + " - " + leave.getLeaveType().getLabel() + " ("
                        + leave.getStartDate().format(DATE) + ") iptal edildi"));
    }

    @Override
    public List<LeaveRecord> findByEmployee(Long employeeId) {
        return leaveRecordRepository.findByEmployeeIdOrderByStartDateDesc(employeeId);
    }

    @Override
    public LeaveBalance getAnnualBalance(Long employeeId, int year) {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> NotFoundException.of("Personel", employeeId));
        return balanceCalculator.calculate(employee, year);
    }

    @Override
    public List<LeaveRecord> findOnLeave(LocalDate date) {
        return leaveRecordRepository.findActiveOn(LeaveStatus.ACTIVE, date);
    }

    @Override
    public Map<LeaveType, String> ruleDescriptions() {
        Map<LeaveType, String> result = new EnumMap<>(LeaveType.class);
        policyRegistry.all().forEach((type, policy) -> result.put(type, policy.ruleDescription()));
        return result;
    }
}

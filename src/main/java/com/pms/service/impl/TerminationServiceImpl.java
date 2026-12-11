package com.pms.service.impl;

import com.pms.domain.AuditAction;
import com.pms.domain.Employee;
import com.pms.domain.EmploymentStatus;
import com.pms.domain.LeaveRecord;
import com.pms.domain.LeaveStatus;
import com.pms.domain.Termination;
import com.pms.dto.TerminationForm;
import com.pms.dto.TerminationSearchCriteria;
import com.pms.event.EmployeeTerminatedEvent;
import com.pms.event.EntityChangedEvent;
import com.pms.exception.BusinessException;
import com.pms.exception.NotFoundException;
import com.pms.repository.AssignmentHistoryRepository;
import com.pms.repository.DepartmentRepository;
import com.pms.repository.EmployeeRepository;
import com.pms.repository.LeaveRecordRepository;
import com.pms.repository.TerminationRepository;
import com.pms.service.TerminationService;
import com.pms.service.spec.TerminationSpecifications;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.Optional;

/**
 * İşten ayrılış işlemleri.
 * Kullanıcı hesabının kapatılması ve bildirimler bu sınıfta yapılmaz; yayınlanan
 * {@link EmployeeTerminatedEvent} olayını dinleyen bileşenler bu işleri üstlenir.
 */
@Service
@Transactional(readOnly = true)
public class TerminationServiceImpl implements TerminationService {

    private static final String ENTITY = "Personel";
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    private final TerminationRepository terminationRepository;
    private final EmployeeRepository employeeRepository;
    private final AssignmentHistoryRepository historyRepository;
    private final LeaveRecordRepository leaveRecordRepository;
    private final DepartmentRepository departmentRepository;
    private final ApplicationEventPublisher eventPublisher;

    public TerminationServiceImpl(TerminationRepository terminationRepository,
                                  EmployeeRepository employeeRepository,
                                  AssignmentHistoryRepository historyRepository,
                                  LeaveRecordRepository leaveRecordRepository,
                                  DepartmentRepository departmentRepository,
                                  ApplicationEventPublisher eventPublisher) {
        this.terminationRepository = terminationRepository;
        this.employeeRepository = employeeRepository;
        this.historyRepository = historyRepository;
        this.leaveRecordRepository = leaveRecordRepository;
        this.departmentRepository = departmentRepository;
        this.eventPublisher = eventPublisher;
    }

    @Override
    @Transactional
    public Termination terminate(Long employeeId, TerminationForm form) {
        Employee employee = employeeRepository.findWithDetailsByIdAndDeletedFalse(employeeId)
                .orElseThrow(() -> NotFoundException.of(ENTITY, employeeId));
        if (employee.getStatus() == EmploymentStatus.TERMINATED || terminationRepository.existsByEmployeeId(employeeId)) {
            throw new BusinessException("Bu personelin ayrılış kaydı zaten mevcut.");
        }
        if (form.getTerminationDate().isBefore(employee.getHireDate())) {
            throw new BusinessException("Ayrılış tarihi işe giriş tarihinden önce olamaz.");
        }

        employee.setStatus(EmploymentStatus.TERMINATED);

        // Güncel görev kaydını kapat
        historyRepository.findFirstByEmployeeIdAndEndDateIsNullOrderByStartDateDesc(employeeId)
                .ifPresent(h -> h.setEndDate(form.getTerminationDate()));

        // Ayrılış tarihinden sonra başlayan izinleri iptal et
        int cancelledLeaves = 0;
        for (LeaveRecord leave : leaveRecordRepository.findByEmployeeIdAndStatusAndEndDateGreaterThan(
                employeeId, LeaveStatus.ACTIVE, form.getTerminationDate())) {
            if (leave.getStartDate().isAfter(form.getTerminationDate())) {
                leave.setStatus(LeaveStatus.CANCELLED);
                cancelledLeaves++;
            }
        }

        // Yöneticisi olduğu departmanlardan yönetici atamasını kaldır
        departmentRepository.findByManagerId(employeeId).forEach(d -> d.setManager(null));

        Termination termination = new Termination();
        termination.setEmployee(employee);
        termination.setTerminationDate(form.getTerminationDate());
        termination.setReason(form.getReason());
        termination.setDescription(form.getDescription());
        termination.setEligibleForRehire(form.isEligibleForRehire());
        Termination saved = terminationRepository.save(termination);

        String description = employee.getFullName() + " işten ayrıldı (" + form.getReason().getLabel() + ", "
                + form.getTerminationDate().format(DATE) + ")"
                + (cancelledLeaves > 0 ? ". İleri tarihli " + cancelledLeaves + " izin iptal edildi." : "");
        eventPublisher.publishEvent(new EntityChangedEvent(ENTITY, employeeId, AuditAction.STATUS_CHANGE, description));
        eventPublisher.publishEvent(new EmployeeTerminatedEvent(employeeId, employee.getFullName(), employee.getEmail(),
                form.getTerminationDate(), form.getReason()));
        return saved;
    }

    @Override
    public Page<Termination> search(TerminationSearchCriteria criteria, Pageable pageable) {
        return terminationRepository.findAll(TerminationSpecifications.matching(criteria), pageable);
    }

    @Override
    public Optional<Termination> findByEmployee(Long employeeId) {
        return terminationRepository.findByEmployeeId(employeeId);
    }
}

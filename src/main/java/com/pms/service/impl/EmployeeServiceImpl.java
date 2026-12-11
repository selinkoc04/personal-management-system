package com.pms.service.impl;

import com.pms.domain.AssignmentChangeType;
import com.pms.domain.AssignmentHistory;
import com.pms.domain.AuditAction;
import com.pms.domain.Department;
import com.pms.domain.Employee;
import com.pms.domain.EmploymentStatus;
import com.pms.domain.Position;
import com.pms.dto.AssignmentChangeForm;
import com.pms.dto.EmployeeForm;
import com.pms.dto.EmployeeSearchCriteria;
import com.pms.event.EmployeeHiredEvent;
import com.pms.event.EntityChangedEvent;
import com.pms.exception.BusinessException;
import com.pms.exception.NotFoundException;
import com.pms.repository.AssignmentHistoryRepository;
import com.pms.repository.DepartmentRepository;
import com.pms.repository.EmployeeRepository;
import com.pms.repository.PositionRepository;
import com.pms.service.EmployeeNumberGenerator;
import com.pms.service.EmployeeService;
import com.pms.service.mapper.EmployeeMapper;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import static com.pms.service.spec.EmployeeSpecifications.matching;

/**
 * Personel işlemleri.
 *
 * <p>DI örneği - <b>Constructor injection</b>: Tüm bağımlılıklar constructor parametresi olarak gelir
 * ve {@code final} alanlarda tutulur. Bu sayede:
 * <ul>
 *   <li>nesne her zaman tüm bağımlılıklarıyla birlikte, tutarlı bir durumda oluşur,</li>
 *   <li>bağımlılıklar sonradan değiştirilemez (immutable),</li>
 *   <li>birim testlerde Spring olmadan {@code new EmployeeServiceImpl(mock1, mock2, ...)} ile
 *       oluşturulabilir (bkz. EmployeeServiceImplTest),</li>
 *   <li>bağımlılık sayısı arttıkça constructor uzar; bu da sınıfın çok fazla iş yaptığını gösteren bir uyarıdır.</li>
 * </ul>
 */
@Service
@Transactional(readOnly = true)
public class EmployeeServiceImpl implements EmployeeService {

    private static final String ENTITY = "Personel";

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final PositionRepository positionRepository;
    private final AssignmentHistoryRepository historyRepository;
    private final EmployeeNumberGenerator numberGenerator;
    private final EmployeeMapper mapper;
    private final ApplicationEventPublisher eventPublisher;

    public EmployeeServiceImpl(EmployeeRepository employeeRepository,
                               DepartmentRepository departmentRepository,
                               PositionRepository positionRepository,
                               AssignmentHistoryRepository historyRepository,
                               EmployeeNumberGenerator numberGenerator,
                               EmployeeMapper mapper,
                               ApplicationEventPublisher eventPublisher) {
        this.employeeRepository = employeeRepository;
        this.departmentRepository = departmentRepository;
        this.positionRepository = positionRepository;
        this.historyRepository = historyRepository;
        this.numberGenerator = numberGenerator;
        this.mapper = mapper;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public Page<Employee> search(EmployeeSearchCriteria criteria, Pageable pageable) {
        return employeeRepository.findAll(matching(criteria), pageable);
    }

    @Override
    public Employee getById(Long id) {
        return employeeRepository.findWithDetailsByIdAndDeletedFalse(id)
                .orElseThrow(() -> NotFoundException.of(ENTITY, id));
    }

    @Override
    public List<Employee> findActiveEmployees() {
        return employeeRepository.findByDeletedFalseAndStatusOrderByFirstNameAscLastNameAsc(EmploymentStatus.ACTIVE);
    }

    @Override
    public EmployeeForm toForm(Long id) {
        return mapper.toForm(getById(id));
    }

    @Override
    @Transactional
    public Employee create(EmployeeForm form) {
        checkUniqueFields(form, null);
        Department department = activeDepartment(form.getDepartmentId());
        Position position = activePosition(form.getPositionId());
        checkSalaryRange(position, form.getSalary());

        Employee employee = new Employee();
        mapper.copyPersonalInfo(form, employee);
        employee.setHireDate(form.getHireDate());
        employee.setEmployeeNumber(numberGenerator.nextNumber(form.getHireDate()));
        employee.setDepartment(department);
        employee.setPosition(position);
        employee.setSalary(form.getSalary());
        employee.setStatus(EmploymentStatus.ACTIVE);
        Employee saved = employeeRepository.save(employee);

        AssignmentHistory history = new AssignmentHistory();
        history.setEmployee(saved);
        history.setDepartment(department);
        history.setPosition(position);
        history.setChangeType(AssignmentChangeType.HIRE);
        history.setStartDate(saved.getHireDate());
        history.setSalary(saved.getSalary());
        history.setNote("İşe giriş");
        historyRepository.save(history);

        eventPublisher.publishEvent(new EntityChangedEvent(ENTITY, saved.getId(), AuditAction.CREATE,
                "Personel eklendi: " + saved.getFullName() + " (" + saved.getEmployeeNumber() + ")"));
        eventPublisher.publishEvent(new EmployeeHiredEvent(saved.getId(), saved.getFullName(),
                saved.getEmail(), saved.getHireDate()));
        return saved;
    }

    @Override
    @Transactional
    public Employee update(Long id, EmployeeForm form) {
        Employee employee = getById(id);
        checkUniqueFields(form, id);
        mapper.copyPersonalInfo(form, employee);
        eventPublisher.publishEvent(new EntityChangedEvent(ENTITY, id, AuditAction.UPDATE,
                "Özlük bilgileri güncellendi: " + employee.getFullName()));
        return employee;
    }

    @Override
    @Transactional
    public void changeAssignment(Long id, AssignmentChangeForm form) {
        Employee employee = getById(id);
        if (!employee.isActive()) {
            throw new BusinessException("Ayrılmış personelin görev bilgileri değiştirilemez.");
        }
        if (form.getChangeType() == AssignmentChangeType.HIRE) {
            throw new BusinessException("'İşe Giriş' türü sadece yeni personel kaydında kullanılır.");
        }
        Department department = activeDepartment(form.getDepartmentId());
        Position position = activePosition(form.getPositionId());
        BigDecimal salary = form.getSalary() != null ? form.getSalary() : employee.getSalary();
        checkSalaryRange(position, salary);

        AssignmentHistory current = historyRepository.findFirstByEmployeeIdAndEndDateIsNullOrderByStartDateDesc(id)
                .orElse(null);
        if (current != null) {
            if (!form.getEffectiveDate().isAfter(current.getStartDate())) {
                throw new BusinessException("Geçerlilik tarihi, mevcut görevin başlangıç tarihinden ("
                        + current.getStartDate() + ") sonra olmalıdır.");
            }
            current.setEndDate(form.getEffectiveDate().minusDays(1));
        }

        AssignmentHistory history = new AssignmentHistory();
        history.setEmployee(employee);
        history.setDepartment(department);
        history.setPosition(position);
        history.setChangeType(form.getChangeType());
        history.setStartDate(form.getEffectiveDate());
        history.setSalary(salary);
        history.setNote(form.getNote());
        historyRepository.save(history);

        String description = String.format("%s: %s / %s → %s / %s", form.getChangeType().getLabel(),
                employee.getDepartment().getName(), employee.getPosition().getTitle(),
                department.getName(), position.getTitle());
        employee.setDepartment(department);
        employee.setPosition(position);
        employee.setSalary(salary);

        eventPublisher.publishEvent(new EntityChangedEvent(ENTITY, id, AuditAction.UPDATE,
                employee.getFullName() + " - " + description));
    }

    @Override
    public List<AssignmentHistory> getAssignmentHistory(Long id) {
        return historyRepository.findByEmployeeIdOrderByStartDateDescIdDesc(id);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Employee employee = getById(id);
        employee.setDeleted(true);
        departmentRepository.findByManagerId(id).forEach(d -> d.setManager(null));
        eventPublisher.publishEvent(new EntityChangedEvent(ENTITY, id, AuditAction.DELETE,
                "Personel kaydı silindi (arşivlendi): " + employee.getFullName()));
    }

    private void checkUniqueFields(EmployeeForm form, Long excludeId) {
        String nationalId = form.getNationalId().trim();
        String email = form.getEmail().trim();
        boolean nationalIdTaken = excludeId == null ? employeeRepository.existsByNationalId(nationalId)
                : employeeRepository.existsByNationalIdAndIdNot(nationalId, excludeId);
        if (nationalIdTaken) {
            throw new BusinessException("Bu T.C. Kimlik No ile kayıtlı başka bir personel var.");
        }
        boolean emailTaken = excludeId == null ? employeeRepository.existsByEmailIgnoreCase(email)
                : employeeRepository.existsByEmailIgnoreCaseAndIdNot(email, excludeId);
        if (emailTaken) {
            throw new BusinessException("Bu e-posta adresi ile kayıtlı başka bir personel var.");
        }
    }

    private Department activeDepartment(Long id) {
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> NotFoundException.of("Departman", id));
        if (!department.isActive()) {
            throw new BusinessException("Pasif departmana personel atanamaz: " + department.getName());
        }
        return department;
    }

    private Position activePosition(Long id) {
        Position position = positionRepository.findById(id).orElseThrow(() -> NotFoundException.of("Görev", id));
        if (!position.isActive()) {
            throw new BusinessException("Pasif göreve personel atanamaz: " + position.getTitle());
        }
        return position;
    }

    private void checkSalaryRange(Position position, BigDecimal salary) {
        if (!position.isSalaryInRange(salary)) {
            throw new BusinessException(String.format("Maaş, '%s' görevinin maaş aralığında olmalıdır (%s - %s).",
                    position.getTitle(),
                    position.getMinSalary() == null ? "-" : position.getMinSalary().toPlainString(),
                    position.getMaxSalary() == null ? "-" : position.getMaxSalary().toPlainString()));
        }
    }
}

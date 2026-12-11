package com.pms.service.impl;

import com.pms.domain.AuditAction;
import com.pms.domain.Department;
import com.pms.domain.Employee;
import com.pms.domain.EmploymentStatus;
import com.pms.dto.DepartmentForm;
import com.pms.dto.DepartmentNode;
import com.pms.event.EntityChangedEvent;
import com.pms.exception.BusinessException;
import com.pms.exception.NotFoundException;
import com.pms.repository.DepartmentRepository;
import com.pms.repository.EmployeeRepository;
import com.pms.repository.PositionRepository;
import com.pms.service.DepartmentService;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class DepartmentServiceImpl implements DepartmentService {

    private static final String ENTITY = "Departman";

    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;
    private final PositionRepository positionRepository;
    private final ApplicationEventPublisher eventPublisher;

    public DepartmentServiceImpl(DepartmentRepository departmentRepository,
                                 EmployeeRepository employeeRepository,
                                 PositionRepository positionRepository,
                                 ApplicationEventPublisher eventPublisher) {
        this.departmentRepository = departmentRepository;
        this.employeeRepository = employeeRepository;
        this.positionRepository = positionRepository;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public List<DepartmentNode> getTree() {
        List<Department> all = departmentRepository.findAll(Sort.by("name"));
        Map<Long, Long> counts = new HashMap<>();
        for (Object[] row : employeeRepository.countByDepartment(EmploymentStatus.ACTIVE)) {
            counts.put((Long) row[0], (Long) row[1]);
        }
        Map<Long, List<Department>> childrenByParent = new HashMap<>();
        List<Department> roots = new ArrayList<>();
        for (Department d : all) {
            if (d.getParent() == null) {
                roots.add(d);
            } else {
                childrenByParent.computeIfAbsent(d.getParent().getId(), k -> new ArrayList<>()).add(d);
            }
        }
        List<DepartmentNode> result = new ArrayList<>();
        roots.sort(Comparator.comparing(Department::getName));
        for (Department root : roots) {
            addNode(root, 0, childrenByParent, counts, result);
        }
        return result;
    }

    private void addNode(Department department, int level, Map<Long, List<Department>> childrenByParent,
                         Map<Long, Long> counts, List<DepartmentNode> result) {
        result.add(new DepartmentNode(department, level, counts.getOrDefault(department.getId(), 0L)));
        for (Department child : childrenByParent.getOrDefault(department.getId(), List.of())) {
            addNode(child, level + 1, childrenByParent, counts, result);
        }
    }

    @Override
    public List<Department> findActive() {
        return departmentRepository.findByActiveTrueOrderByNameAsc();
    }

    @Override
    public Department getById(Long id) {
        return departmentRepository.findWithDetailsById(id).orElseThrow(() -> NotFoundException.of(ENTITY, id));
    }

    @Override
    public DepartmentForm toForm(Long id) {
        Department d = getById(id);
        DepartmentForm form = new DepartmentForm();
        form.setId(d.getId());
        form.setCode(d.getCode());
        form.setName(d.getName());
        form.setDescription(d.getDescription());
        form.setParentId(d.getParent() != null ? d.getParent().getId() : null);
        form.setManagerId(d.getManager() != null ? d.getManager().getId() : null);
        return form;
    }

    @Override
    @Transactional
    public Department save(DepartmentForm form) {
        String code = form.getCode().trim().toUpperCase();
        boolean isNew = form.isNew();
        Department department = isNew ? new Department() : getById(form.getId());

        boolean codeTaken = isNew ? departmentRepository.existsByCodeIgnoreCase(code)
                : departmentRepository.existsByCodeIgnoreCaseAndIdNot(code, form.getId());
        if (codeTaken) {
            throw new BusinessException("Bu departman kodu zaten kullanılıyor: " + code);
        }

        department.setCode(code);
        department.setName(form.getName().trim());
        department.setDescription(form.getDescription());
        department.setParent(resolveParent(department, form.getParentId()));
        department.setManager(resolveManager(form.getManagerId()));
        Department saved = departmentRepository.save(department);

        eventPublisher.publishEvent(new EntityChangedEvent(ENTITY, saved.getId(),
                isNew ? AuditAction.CREATE : AuditAction.UPDATE,
                (isNew ? "Departman oluşturuldu: " : "Departman güncellendi: ") + saved.getName()));
        return saved;
    }

    /** Üst departmanı belirler; departmanın kendisini veya alt departmanlarını üst olarak seçmeyi engeller. */
    private Department resolveParent(Department department, Long parentId) {
        if (parentId == null) {
            return null;
        }
        Department parent = departmentRepository.findById(parentId)
                .orElseThrow(() -> NotFoundException.of("Üst departman", parentId));
        for (Department cursor = parent; cursor != null; cursor = cursor.getParent()) {
            if (!department.isNew() && cursor.getId().equals(department.getId())) {
                throw new BusinessException("Bir departman kendisinin veya alt departmanının altına taşınamaz.");
            }
        }
        return parent;
    }

    private Employee resolveManager(Long managerId) {
        if (managerId == null) {
            return null;
        }
        Employee manager = employeeRepository.findById(managerId)
                .orElseThrow(() -> NotFoundException.of("Personel", managerId));
        if (!manager.isActive()) {
            throw new BusinessException("Ayrılmış bir personel departman yöneticisi olarak atanamaz.");
        }
        return manager;
    }

    @Override
    @Transactional
    public void toggleActive(Long id) {
        Department department = getById(id);
        if (department.isActive()
                && employeeRepository.existsByDepartmentIdAndDeletedFalseAndStatus(id, EmploymentStatus.ACTIVE)) {
            throw new BusinessException("Aktif personeli bulunan departman pasif yapılamaz.");
        }
        department.setActive(!department.isActive());
        eventPublisher.publishEvent(new EntityChangedEvent(ENTITY, id, AuditAction.STATUS_CHANGE,
                department.getName() + (department.isActive() ? " aktif yapıldı" : " pasif yapıldı")));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Department department = getById(id);
        if (employeeRepository.existsByDepartmentIdAndDeletedFalse(id)) {
            throw new BusinessException("Personel kaydı bulunan departman silinemez. Bunun yerine pasif yapabilirsiniz.");
        }
        if (departmentRepository.existsByParentId(id)) {
            throw new BusinessException("Alt departmanı bulunan departman silinemez.");
        }
        if (positionRepository.existsByDepartmentId(id)) {
            throw new BusinessException("Bu departmana bağlı görev tanımları var. Önce görevleri güncelleyiniz.");
        }
        departmentRepository.delete(department);
        eventPublisher.publishEvent(new EntityChangedEvent(ENTITY, id, AuditAction.DELETE,
                "Departman silindi: " + department.getName()));
    }
}

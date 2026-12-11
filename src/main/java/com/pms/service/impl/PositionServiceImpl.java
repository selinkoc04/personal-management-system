package com.pms.service.impl;

import com.pms.domain.AuditAction;
import com.pms.domain.Position;
import com.pms.dto.PositionForm;
import com.pms.event.EntityChangedEvent;
import com.pms.exception.BusinessException;
import com.pms.exception.NotFoundException;
import com.pms.repository.DepartmentRepository;
import com.pms.repository.EmployeeRepository;
import com.pms.repository.PositionRepository;
import com.pms.service.PositionService;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class PositionServiceImpl implements PositionService {

    private static final String ENTITY = "Görev";

    private final PositionRepository positionRepository;
    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;
    private final ApplicationEventPublisher eventPublisher;

    public PositionServiceImpl(PositionRepository positionRepository,
                               DepartmentRepository departmentRepository,
                               EmployeeRepository employeeRepository,
                               ApplicationEventPublisher eventPublisher) {
        this.positionRepository = positionRepository;
        this.departmentRepository = departmentRepository;
        this.employeeRepository = employeeRepository;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public List<Position> findAll() {
        return positionRepository.findAll(Sort.by("title"));
    }

    @Override
    public List<Position> findActive() {
        return positionRepository.findByActiveTrueOrderByTitleAsc();
    }

    @Override
    public Position getById(Long id) {
        return positionRepository.findById(id).orElseThrow(() -> NotFoundException.of(ENTITY, id));
    }

    @Override
    public PositionForm toForm(Long id) {
        Position p = getById(id);
        PositionForm form = new PositionForm();
        form.setId(p.getId());
        form.setCode(p.getCode());
        form.setTitle(p.getTitle());
        form.setDescription(p.getDescription());
        form.setDepartmentId(p.getDepartment() != null ? p.getDepartment().getId() : null);
        form.setMinSalary(p.getMinSalary());
        form.setMaxSalary(p.getMaxSalary());
        return form;
    }

    @Override
    @Transactional
    public Position save(PositionForm form) {
        String code = form.getCode().trim().toUpperCase();
        boolean isNew = form.isNew();
        boolean codeTaken = isNew ? positionRepository.existsByCodeIgnoreCase(code)
                : positionRepository.existsByCodeIgnoreCaseAndIdNot(code, form.getId());
        if (codeTaken) {
            throw new BusinessException("Bu görev kodu zaten kullanılıyor: " + code);
        }
        if (form.getMinSalary() != null && form.getMaxSalary() != null
                && form.getMinSalary().compareTo(form.getMaxSalary()) > 0) {
            throw new BusinessException("En düşük maaş, en yüksek maaştan büyük olamaz.");
        }

        Position position = isNew ? new Position() : getById(form.getId());
        position.setCode(code);
        position.setTitle(form.getTitle().trim());
        position.setDescription(form.getDescription());
        position.setDepartment(form.getDepartmentId() == null ? null
                : departmentRepository.findById(form.getDepartmentId())
                .orElseThrow(() -> NotFoundException.of("Departman", form.getDepartmentId())));
        position.setMinSalary(form.getMinSalary());
        position.setMaxSalary(form.getMaxSalary());
        Position saved = positionRepository.save(position);

        eventPublisher.publishEvent(new EntityChangedEvent(ENTITY, saved.getId(),
                isNew ? AuditAction.CREATE : AuditAction.UPDATE,
                (isNew ? "Görev oluşturuldu: " : "Görev güncellendi: ") + saved.getTitle()));
        return saved;
    }

    @Override
    @Transactional
    public void toggleActive(Long id) {
        Position position = getById(id);
        position.setActive(!position.isActive());
        eventPublisher.publishEvent(new EntityChangedEvent(ENTITY, id, AuditAction.STATUS_CHANGE,
                position.getTitle() + (position.isActive() ? " aktif yapıldı" : " pasif yapıldı")));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Position position = getById(id);
        if (employeeRepository.existsByPositionIdAndDeletedFalse(id)) {
            throw new BusinessException("Bu görevde personel kaydı bulunduğu için silinemez. Bunun yerine pasif yapabilirsiniz.");
        }
        positionRepository.delete(position);
        eventPublisher.publishEvent(new EntityChangedEvent(ENTITY, id, AuditAction.DELETE,
                "Görev silindi: " + position.getTitle()));
    }
}

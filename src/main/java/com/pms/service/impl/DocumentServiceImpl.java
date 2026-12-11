package com.pms.service.impl;

import com.pms.domain.AuditAction;
import com.pms.domain.Employee;
import com.pms.domain.EmployeeDocument;
import com.pms.dto.DocumentUploadForm;
import com.pms.event.EntityChangedEvent;
import com.pms.exception.NotFoundException;
import com.pms.repository.EmployeeDocumentRepository;
import com.pms.repository.EmployeeRepository;
import com.pms.service.DocumentService;
import com.pms.service.FileStorageService;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * Özlük belgeleri. Dosyanın nereye/nasıl kaydedildiğini bilmez;
 * bu iş enjekte edilen {@link FileStorageService} arayüzüne aittir.
 */
@Service
@Transactional(readOnly = true)
public class DocumentServiceImpl implements DocumentService {

    private static final String ENTITY = "Belge";

    private final EmployeeDocumentRepository documentRepository;
    private final EmployeeRepository employeeRepository;
    private final FileStorageService fileStorageService;
    private final ApplicationEventPublisher eventPublisher;

    public DocumentServiceImpl(EmployeeDocumentRepository documentRepository,
                               EmployeeRepository employeeRepository,
                               FileStorageService fileStorageService,
                               ApplicationEventPublisher eventPublisher) {
        this.documentRepository = documentRepository;
        this.employeeRepository = employeeRepository;
        this.fileStorageService = fileStorageService;
        this.eventPublisher = eventPublisher;
    }

    @Override
    @Transactional
    public EmployeeDocument upload(Long employeeId, DocumentUploadForm form) {
        Employee employee = employeeRepository.findWithDetailsByIdAndDeletedFalse(employeeId)
                .orElseThrow(() -> NotFoundException.of("Personel", employeeId));
        String storedName = fileStorageService.store(form.getFile());

        EmployeeDocument document = new EmployeeDocument();
        document.setEmployee(employee);
        document.setDocumentType(form.getDocumentType());
        document.setTitle(form.getTitle().trim());
        document.setOriginalFileName(StringUtils.cleanPath(String.valueOf(form.getFile().getOriginalFilename())));
        document.setStoredFileName(storedName);
        document.setContentType(form.getFile().getContentType());
        document.setFileSize(form.getFile().getSize());
        EmployeeDocument saved = documentRepository.save(document);

        eventPublisher.publishEvent(new EntityChangedEvent(ENTITY, saved.getId(), AuditAction.UPLOAD,
                employee.getFullName() + " için belge yüklendi: " + saved.getTitle()));
        return saved;
    }

    @Override
    public List<EmployeeDocument> findByEmployee(Long employeeId) {
        return documentRepository.findByEmployeeIdOrderByCreatedAtDesc(employeeId);
    }

    @Override
    public EmployeeDocument getById(Long id) {
        return documentRepository.findById(id).orElseThrow(() -> NotFoundException.of(ENTITY, id));
    }

    @Override
    public Resource loadFile(EmployeeDocument document) {
        return fileStorageService.load(document.getStoredFileName());
    }

    @Override
    @Transactional
    public Long delete(Long id) {
        EmployeeDocument document = getById(id);
        Long employeeId = document.getEmployee().getId();
        documentRepository.delete(document);
        fileStorageService.delete(document.getStoredFileName());
        eventPublisher.publishEvent(new EntityChangedEvent(ENTITY, id, AuditAction.DELETE,
                "Belge silindi: " + document.getTitle()));
        return employeeId;
    }
}

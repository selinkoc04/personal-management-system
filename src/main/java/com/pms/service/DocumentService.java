package com.pms.service;

import com.pms.domain.EmployeeDocument;
import com.pms.dto.DocumentUploadForm;
import org.springframework.core.io.Resource;

import java.util.List;

public interface DocumentService {

    EmployeeDocument upload(Long employeeId, DocumentUploadForm form);

    List<EmployeeDocument> findByEmployee(Long employeeId);

    EmployeeDocument getById(Long id);

    Resource loadFile(EmployeeDocument document);

    /** Belgeyi siler ve bağlı olduğu personelin id'sini döndürür. */
    Long delete(Long id);
}

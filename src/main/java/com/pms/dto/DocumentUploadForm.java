package com.pms.dto;

import com.pms.domain.DocumentType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.web.multipart.MultipartFile;

public class DocumentUploadForm {

    @NotNull(message = "Belge türünü seçiniz")
    private DocumentType documentType;

    @NotBlank(message = "Belge başlığı zorunludur")
    @Size(max = 150)
    private String title;

    private MultipartFile file;

    public DocumentType getDocumentType() {
        return documentType;
    }

    public void setDocumentType(DocumentType documentType) {
        this.documentType = documentType;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public MultipartFile getFile() {
        return file;
    }

    public void setFile(MultipartFile file) {
        this.file = file;
    }
}

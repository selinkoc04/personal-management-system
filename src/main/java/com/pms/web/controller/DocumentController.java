package com.pms.web.controller;

import com.pms.domain.EmployeeDocument;
import com.pms.dto.DocumentUploadForm;
import com.pms.exception.BusinessException;
import com.pms.service.DocumentService;
import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.nio.charset.StandardCharsets;

@Controller
public class DocumentController {

    private final DocumentService documentService;

    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }

    @PostMapping("/employees/{employeeId}/documents")
    public String upload(@PathVariable Long employeeId, @Valid @ModelAttribute("uploadForm") DocumentUploadForm form,
                         BindingResult result, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            redirect.addFlashAttribute("errorMessage", result.getAllErrors().get(0).getDefaultMessage());
        } else {
            try {
                documentService.upload(employeeId, form);
                redirect.addFlashAttribute("successMessage", "Belge yüklendi: " + form.getTitle());
            } catch (BusinessException ex) {
                redirect.addFlashAttribute("errorMessage", ex.getMessage());
            }
        }
        return "redirect:/employees/" + employeeId + "#documents";
    }

    @GetMapping("/documents/{id}/download")
    public ResponseEntity<Resource> download(@PathVariable Long id) {
        EmployeeDocument document = documentService.getById(id);
        Resource file = documentService.loadFile(document);
        MediaType mediaType = document.getContentType() != null
                ? MediaType.parseMediaType(document.getContentType()) : MediaType.APPLICATION_OCTET_STREAM;
        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(document.getOriginalFileName(), StandardCharsets.UTF_8).build().toString())
                .body(file);
    }

    @PostMapping("/documents/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        Long employeeId = documentService.delete(id);
        redirect.addFlashAttribute("successMessage", "Belge silindi.");
        return "redirect:/employees/" + employeeId + "#documents";
    }
}

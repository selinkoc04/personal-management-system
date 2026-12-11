package com.pms.web.controller;

import com.pms.dto.AuditLogSearchCriteria;
import com.pms.service.AuditLogService;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/audit-logs")
public class AuditLogController {

    private static final List<String> ENTITY_TYPES = List.of("Personel", "Departman", "Görev", "İzin", "Belge", "Kullanıcı");

    private final AuditLogService auditLogService;

    public AuditLogController(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    @GetMapping
    public String list(AuditLogSearchCriteria criteria,
                       @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable,
                       Model model) {
        model.addAttribute("page", auditLogService.search(criteria, pageable));
        model.addAttribute("criteria", criteria);
        model.addAttribute("entityTypes", ENTITY_TYPES);
        return "audit-logs/list";
    }
}

package com.pms.web.controller;

import com.pms.service.AuditLogService;
import com.pms.service.DashboardService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Ana sayfa. Controller'lar da birer bean'dir; servisler constructor üzerinden enjekte edilir.
 * Controller servislerin arayüzlerini bilir, implementasyonlarını bilmez.
 */
@Controller
public class DashboardController {

    private final DashboardService dashboardService;
    private final AuditLogService auditLogService;

    public DashboardController(DashboardService dashboardService, AuditLogService auditLogService) {
        this.dashboardService = dashboardService;
        this.auditLogService = auditLogService;
    }

    @GetMapping("/")
    public String dashboard(Authentication authentication, Model model) {
        boolean isStaff = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ROLE_HR"));
        if (!isStaff) {
            return "redirect:/profile";
        }
        model.addAttribute("stats", dashboardService.getStats());
        model.addAttribute("recentLogs", auditLogService.findRecent());
        return "dashboard";
    }
}

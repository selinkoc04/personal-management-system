package com.pms.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Rol bazlı erişim kurallarının testi. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SecurityAccessTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void anonymousUserIsRedirectedToLogin() throws Exception {
        mvc.perform(get("/employees")).andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void employeeCannotSeePersonnelList() throws Exception {
        mvc.perform(get("/employees")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void employeeIsRedirectedFromDashboardToProfile() throws Exception {
        mvc.perform(get("/")).andExpect(redirectedUrl("/profile"));
    }

    @Test
    @WithMockUser(roles = "HR")
    void hrCanSeePersonnelButNotUserManagement() throws Exception {
        mvc.perform(get("/employees")).andExpect(status().isOk());
        mvc.perform(get("/users")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminCanSeeUserManagementAndAuditLogs() throws Exception {
        mvc.perform(get("/users")).andExpect(status().isOk());
        mvc.perform(get("/audit-logs")).andExpect(status().isOk());
    }

    @Test
    void apiRequiresBasicAuthentication() throws Exception {
        mvc.perform(get("/api/employees")).andExpect(status().isUnauthorized());
        // Test profilinde demo veri yok, ancak AdminUserInitializer admin hesabını oluşturur
        mvc.perform(get("/api/employees").with(httpBasic("admin", "admin123"))).andExpect(status().isOk());
    }
}

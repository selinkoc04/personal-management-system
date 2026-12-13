package com.pms.web;

import com.jayway.jsonpath.JsonPath;
import com.pms.domain.Department;
import com.pms.domain.Position;
import com.pms.repository.DepartmentRepository;
import com.pms.repository.PositionRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Personel REST API'sinin yazma uçlarının testi. Her test sonunda veriler geri alınır. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class EmployeeApiTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private DepartmentRepository departmentRepository;
    @Autowired
    private PositionRepository positionRepository;

    @Test
    @WithMockUser(roles = "HR")
    void hrCanCreateButOnlyAdminCanDelete() throws Exception {
        String response = mvc.perform(post("/api/employees").contentType(MediaType.APPLICATION_JSON)
                        .content(employeeJson("10000000146")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.employeeNumber").isNotEmpty())
                .andReturn().getResponse().getContentAsString();
        Integer id = JsonPath.read(response, "$.id");

        mvc.perform(delete("/api/employees/" + id)).andExpect(status().isForbidden());
        mvc.perform(delete("/api/employees/" + id).with(user("admin").roles("ADMIN")))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/employees/" + id)).andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(roles = "HR")
    void invalidRequestsReturnBadRequest() throws Exception {
        mvc.perform(post("/api/employees").contentType(MediaType.APPLICATION_JSON)
                .content(employeeJson("12345678901"))).andExpect(status().isBadRequest());
        mvc.perform(post("/api/employees").contentType(MediaType.APPLICATION_JSON)
                .content("{\"gender\": \"YANLIS\"}")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").isNotEmpty());
    }

    private String employeeJson(String nationalId) {
        Department department = new Department();
        department.setCode("TST");
        department.setName("Test Departmanı");
        departmentRepository.save(department);
        Position position = new Position();
        position.setCode("TST");
        position.setTitle("Test Görevi");
        positionRepository.save(position);
        return """
                {"firstName": "Derya", "lastName": "Yalçın", "nationalId": "%s", "birthDate": "1998-05-20",
                 "gender": "FEMALE", "email": "derya@example.com", "hireDate": "2026-12-01",
                 "departmentId": %d, "positionId": %d}
                """.formatted(nationalId, department.getId(), position.getId());
    }
}

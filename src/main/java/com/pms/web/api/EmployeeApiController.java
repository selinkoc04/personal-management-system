package com.pms.web.api;

import com.pms.dto.EmployeeSearchCriteria;
import com.pms.service.EmployeeService;
import com.pms.service.LeaveService;
import com.pms.web.api.dto.EmployeeResponse;
import com.pms.web.api.dto.LeaveBalanceResponse;
import com.pms.web.api.dto.LeaveResponse;
import com.pms.web.api.dto.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

/**
 * Personel REST API'si. Web arayüzündeki controller ile AYNI servis bean'ini kullanır;
 * iş kuralları tek yerde (serviste) durur, sadece sunum katmanı farklıdır.
 */
@RestController
@RequestMapping("/api/employees")
@Tag(name = "Personel", description = "Personel kayıtları")
public class EmployeeApiController {

    private final EmployeeService employeeService;
    private final LeaveService leaveService;
    private final Clock clock;

    public EmployeeApiController(EmployeeService employeeService, LeaveService leaveService, Clock clock) {
        this.employeeService = employeeService;
        this.leaveService = leaveService;
        this.clock = clock;
    }

    @GetMapping
    @Operation(summary = "Personel listesi (filtreleme ve sayfalama destekli)")
    public PageResponse<EmployeeResponse> list(@ParameterObject EmployeeSearchCriteria criteria,
                                               @ParameterObject @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return PageResponse.of(employeeService.search(criteria, pageable), EmployeeResponse::from);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Personel detayı")
    public EmployeeResponse get(@PathVariable Long id) {
        return EmployeeResponse.from(employeeService.getById(id));
    }

    @GetMapping("/{id}/leaves")
    @Operation(summary = "Personelin izin kayıtları")
    public List<LeaveResponse> leaves(@PathVariable Long id) {
        employeeService.getById(id); // personel yoksa 404
        return leaveService.findByEmployee(id).stream().map(LeaveResponse::from).toList();
    }

    @GetMapping("/{id}/leave-balance")
    @Operation(summary = "Personelin yıllık izin bakiyesi")
    public LeaveBalanceResponse leaveBalance(@PathVariable Long id, @RequestParam(required = false) Integer year) {
        int targetYear = year != null ? year : LocalDate.now(clock).getYear();
        return LeaveBalanceResponse.from(leaveService.getAnnualBalance(id, targetYear));
    }
}

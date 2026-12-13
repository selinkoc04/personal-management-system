package com.pms.web.api;

import com.pms.dto.AssignmentChangeForm;
import com.pms.dto.EmployeeForm;
import com.pms.dto.EmployeeSearchCriteria;
import com.pms.dto.TerminationForm;
import com.pms.service.EmployeeService;
import com.pms.service.LeaveService;
import com.pms.service.TerminationService;
import com.pms.web.api.dto.EmployeeResponse;
import com.pms.web.api.dto.LeaveBalanceResponse;
import com.pms.web.api.dto.LeaveResponse;
import com.pms.web.api.dto.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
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
    private final TerminationService terminationService;
    private final Clock clock;

    public EmployeeApiController(EmployeeService employeeService, LeaveService leaveService,
                                 TerminationService terminationService, Clock clock) {
        this.employeeService = employeeService;
        this.leaveService = leaveService;
        this.terminationService = terminationService;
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

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Yeni personel kaydı (sicil no otomatik üretilir)")
    public EmployeeResponse create(@Valid @RequestBody EmployeeForm form) {
        return EmployeeResponse.from(employeeService.create(form));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Özlük bilgilerini güncelle",
            description = "Tüm özlük alanları gönderilmelidir; gönderilmeyen isteğe bağlı alanlar boşaltılır. "
                    + "İşe giriş tarihi, departman, görev ve maaş bu uçtan değişmez; görev değişikliği ucu kullanılır.")
    public EmployeeResponse update(@PathVariable Long id, @Valid @RequestBody EmployeeForm form) {
        return EmployeeResponse.from(employeeService.update(id, form));
    }

    @PostMapping("/{id}/assignment")
    @Operation(summary = "Görev değişikliği (terfi, transfer, maaş düzenlemesi)")
    public EmployeeResponse changeAssignment(@PathVariable Long id, @Valid @RequestBody AssignmentChangeForm form) {
        employeeService.changeAssignment(id, form);
        return EmployeeResponse.from(employeeService.getById(id));
    }

    @PostMapping("/{id}/terminate")
    @Operation(summary = "İşten ayrılış kaydı oluştur")
    public EmployeeResponse terminate(@PathVariable Long id, @Valid @RequestBody TerminationForm form) {
        terminationService.terminate(id, form);
        return EmployeeResponse.from(employeeService.getById(id));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Personel kaydını sil (soft delete, sadece ADMIN)")
    public void delete(@PathVariable Long id) {
        employeeService.delete(id);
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

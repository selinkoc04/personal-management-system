package com.pms.web.controller;

import com.pms.domain.AssignmentChangeType;
import com.pms.domain.DocumentType;
import com.pms.domain.EducationLevel;
import com.pms.domain.Employee;
import com.pms.domain.EmploymentStatus;
import com.pms.domain.Gender;
import com.pms.domain.MaritalStatus;
import com.pms.domain.TerminationReason;
import com.pms.dto.AssignmentChangeForm;
import com.pms.dto.DocumentUploadForm;
import com.pms.dto.EmployeeForm;
import com.pms.dto.EmployeeSearchCriteria;
import com.pms.dto.TerminationForm;
import com.pms.exception.BusinessException;
import com.pms.service.AuditLogService;
import com.pms.service.DepartmentService;
import com.pms.service.DocumentService;
import com.pms.service.EmployeeService;
import com.pms.service.LeaveService;
import com.pms.service.PositionService;
import com.pms.service.TerminationService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Arrays;

@Controller
@RequestMapping("/employees")
public class EmployeeController {

    private final EmployeeService employeeService;
    private final DepartmentService departmentService;
    private final PositionService positionService;
    private final LeaveService leaveService;
    private final DocumentService documentService;
    private final TerminationService terminationService;
    private final AuditLogService auditLogService;
    private final Clock clock;

    public EmployeeController(EmployeeService employeeService,
                              DepartmentService departmentService,
                              PositionService positionService,
                              LeaveService leaveService,
                              DocumentService documentService,
                              TerminationService terminationService,
                              AuditLogService auditLogService,
                              Clock clock) {
        this.employeeService = employeeService;
        this.departmentService = departmentService;
        this.positionService = positionService;
        this.leaveService = leaveService;
        this.documentService = documentService;
        this.terminationService = terminationService;
        this.auditLogService = auditLogService;
        this.clock = clock;
    }

    // ---------------------------------------------------------------- Liste

    @GetMapping
    public String list(EmployeeSearchCriteria criteria,
                       @PageableDefault(size = 10, sort = {"firstName", "lastName"}) Pageable pageable,
                       Model model) {
        model.addAttribute("page", employeeService.search(criteria, pageable));
        model.addAttribute("criteria", criteria);
        model.addAttribute("departments", departmentService.findActive());
        model.addAttribute("positions", positionService.findAll());
        model.addAttribute("statuses", EmploymentStatus.values());
        return "employees/list";
    }

    // ---------------------------------------------------------------- Detay

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Employee employee = employeeService.getById(id);
        LocalDate today = LocalDate.now(clock);
        model.addAttribute("employee", employee);
        model.addAttribute("today", today);
        model.addAttribute("history", employeeService.getAssignmentHistory(id));
        model.addAttribute("leaves", leaveService.findByEmployee(id));
        model.addAttribute("balance", leaveService.getAnnualBalance(id, today.getYear()));
        model.addAttribute("documents", documentService.findByEmployee(id));
        model.addAttribute("termination", terminationService.findByEmployee(id).orElse(null));
        model.addAttribute("auditLogs", auditLogService.findForEntity("Personel", id));
        if (!model.containsAttribute("uploadForm")) {
            model.addAttribute("uploadForm", new DocumentUploadForm());
        }
        model.addAttribute("documentTypes", DocumentType.values());
        return "employees/detail";
    }

    // ---------------------------------------------------------------- Ekle / Düzenle

    @GetMapping("/new")
    public String newForm(Model model) {
        EmployeeForm form = new EmployeeForm();
        form.setHireDate(LocalDate.now(clock));
        model.addAttribute("employeeForm", form);
        return prepareForm(model);
    }

    @PostMapping("/new")
    public String create(@Valid @ModelAttribute("employeeForm") EmployeeForm form, BindingResult result,
                         Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return prepareForm(model);
        }
        try {
            Employee saved = employeeService.create(form);
            redirect.addFlashAttribute("successMessage",
                    saved.getFullName() + " kaydedildi. Sicil No: " + saved.getEmployeeNumber());
            return "redirect:/employees/" + saved.getId();
        } catch (BusinessException ex) {
            result.reject("business", ex.getMessage());
            return prepareForm(model);
        }
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("employeeForm", employeeService.toForm(id));
        return prepareForm(model);
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("employeeForm") EmployeeForm form,
                         BindingResult result, Model model, RedirectAttributes redirect) {
        form.setId(id);
        if (result.hasErrors()) {
            return prepareForm(model);
        }
        try {
            employeeService.update(id, form);
            redirect.addFlashAttribute("successMessage", "Özlük bilgileri güncellendi.");
            return "redirect:/employees/" + id;
        } catch (BusinessException ex) {
            result.reject("business", ex.getMessage());
            return prepareForm(model);
        }
    }

    private String prepareForm(Model model) {
        model.addAttribute("departments", departmentService.findActive());
        model.addAttribute("positions", positionService.findActive());
        model.addAttribute("genders", Gender.values());
        model.addAttribute("maritalStatuses", MaritalStatus.values());
        model.addAttribute("educationLevels", EducationLevel.values());
        return "employees/form";
    }

    // ---------------------------------------------------------------- Görev değişikliği

    @GetMapping("/{id}/assignment")
    public String assignmentForm(@PathVariable Long id, Model model) {
        Employee employee = employeeService.getById(id);
        AssignmentChangeForm form = new AssignmentChangeForm();
        form.setDepartmentId(employee.getDepartment().getId());
        form.setPositionId(employee.getPosition().getId());
        form.setSalary(employee.getSalary());
        form.setEffectiveDate(LocalDate.now(clock));
        model.addAttribute("assignmentForm", form);
        return prepareAssignmentForm(employee, model);
    }

    @PostMapping("/{id}/assignment")
    public String changeAssignment(@PathVariable Long id,
                                   @Valid @ModelAttribute("assignmentForm") AssignmentChangeForm form,
                                   BindingResult result, Model model, RedirectAttributes redirect) {
        if (!result.hasErrors()) {
            try {
                employeeService.changeAssignment(id, form);
                redirect.addFlashAttribute("successMessage", form.getChangeType().getLabel() + " kaydedildi.");
                return "redirect:/employees/" + id;
            } catch (BusinessException ex) {
                result.reject("business", ex.getMessage());
            }
        }
        return prepareAssignmentForm(employeeService.getById(id), model);
    }

    private String prepareAssignmentForm(Employee employee, Model model) {
        model.addAttribute("employee", employee);
        model.addAttribute("departments", departmentService.findActive());
        model.addAttribute("positions", positionService.findActive());
        model.addAttribute("changeTypes", Arrays.stream(AssignmentChangeType.values())
                .filter(t -> t != AssignmentChangeType.HIRE).toList());
        return "employees/assignment";
    }

    // ---------------------------------------------------------------- İşten ayrılış

    @GetMapping("/{id}/terminate")
    public String terminateForm(@PathVariable Long id, Model model) {
        TerminationForm form = new TerminationForm();
        form.setTerminationDate(LocalDate.now(clock));
        model.addAttribute("terminationForm", form);
        return prepareTerminateForm(id, model);
    }

    @PostMapping("/{id}/terminate")
    public String terminate(@PathVariable Long id, @Valid @ModelAttribute("terminationForm") TerminationForm form,
                            BindingResult result, Model model, RedirectAttributes redirect) {
        if (!result.hasErrors()) {
            try {
                terminationService.terminate(id, form);
                redirect.addFlashAttribute("successMessage", "İşten ayrılış kaydı oluşturuldu.");
                return "redirect:/employees/" + id;
            } catch (BusinessException ex) {
                result.reject("business", ex.getMessage());
            }
        }
        return prepareTerminateForm(id, model);
    }

    private String prepareTerminateForm(Long id, Model model) {
        Employee employee = employeeService.getById(id);
        model.addAttribute("employee", employee);
        model.addAttribute("reasons", TerminationReason.values());
        model.addAttribute("balance", leaveService.getAnnualBalance(id, LocalDate.now(clock).getYear()));
        return "employees/terminate";
    }

    // ---------------------------------------------------------------- Silme (sadece ADMIN)

    @PostMapping("/{id}/delete")
    @PreAuthorize("hasRole('ADMIN')")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        employeeService.delete(id);
        redirect.addFlashAttribute("successMessage", "Personel kaydı silindi (arşivlendi).");
        return "redirect:/employees";
    }
}

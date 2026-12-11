package com.pms.web.controller;

import com.pms.domain.LeaveStatus;
import com.pms.domain.LeaveType;
import com.pms.dto.LeaveBalance;
import com.pms.dto.LeaveForm;
import com.pms.dto.LeaveSearchCriteria;
import com.pms.exception.BusinessException;
import com.pms.service.DepartmentService;
import com.pms.service.EmployeeService;
import com.pms.service.LeaveService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

@Controller
@RequestMapping("/leaves")
public class LeaveController {

    private final LeaveService leaveService;
    private final EmployeeService employeeService;
    private final DepartmentService departmentService;
    private final Clock clock;

    public LeaveController(LeaveService leaveService, EmployeeService employeeService,
                           DepartmentService departmentService, Clock clock) {
        this.leaveService = leaveService;
        this.employeeService = employeeService;
        this.departmentService = departmentService;
        this.clock = clock;
    }

    @GetMapping
    public String list(LeaveSearchCriteria criteria,
                       @PageableDefault(size = 15, sort = "startDate", direction = Sort.Direction.DESC) Pageable pageable,
                       Model model) {
        int currentYear = LocalDate.now(clock).getYear();
        model.addAttribute("page", leaveService.search(criteria, pageable));
        model.addAttribute("criteria", criteria);
        model.addAttribute("departments", departmentService.findActive());
        model.addAttribute("leaveTypes", LeaveType.values());
        model.addAttribute("statuses", LeaveStatus.values());
        model.addAttribute("years", IntStream.rangeClosed(currentYear - 3, currentYear + 1).boxed()
                .sorted((a, b) -> b - a).toList());
        model.addAttribute("onLeaveToday", leaveService.findOnLeave(LocalDate.now(clock)));
        return "leaves/list";
    }

    @GetMapping("/new")
    public String newForm(@RequestParam(required = false) Long employeeId, Model model) {
        LocalDate today = LocalDate.now(clock);
        model.addAttribute("leaveForm", new LeaveForm(employeeId, LeaveType.ANNUAL, today, today, null));
        return prepareForm(model);
    }

    @PostMapping("/new")
    public String create(@Valid @ModelAttribute("leaveForm") LeaveForm form, BindingResult result,
                         Model model, RedirectAttributes redirect) {
        if (!result.hasErrors()) {
            try {
                var saved = leaveService.create(form);
                redirect.addFlashAttribute("successMessage",
                        saved.getDayCount() + " gün " + saved.getLeaveType().getLabel() + " kaydedildi.");
                return "redirect:/leaves";
            } catch (BusinessException ex) {
                result.reject("business", ex.getMessage());
            }
        }
        return prepareForm(model);
    }

    @PostMapping("/{id}/cancel")
    public String cancel(@PathVariable Long id, RedirectAttributes redirect) {
        leaveService.cancel(id);
        redirect.addFlashAttribute("successMessage", "İzin kaydı iptal edildi.");
        return "redirect:/leaves";
    }

    /** İzin formunda personel seçildiğinde yıllık izin bakiyesini göstermek için (fetch ile çağrılır). */
    @GetMapping("/balance/{employeeId}")
    @ResponseBody
    public Map<String, Integer> balance(@PathVariable Long employeeId) {
        LeaveBalance b = leaveService.getAnnualBalance(employeeId, LocalDate.now(clock).getYear());
        return Map.of("year", b.year(), "seniorityYears", b.seniorityYears(), "entitlement", b.entitlement(),
                "used", b.used(), "remaining", b.remaining());
    }

    private String prepareForm(Model model) {
        model.addAttribute("employees", employeeService.findActiveEmployees());
        model.addAttribute("leaveTypes", List.of(LeaveType.values()));
        model.addAttribute("rules", leaveService.ruleDescriptions());
        return "leaves/form";
    }
}

package com.pms.web.controller;

import com.pms.dto.DepartmentForm;
import com.pms.exception.BusinessException;
import com.pms.service.DepartmentService;
import com.pms.service.EmployeeService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/departments")
public class DepartmentController {

    private final DepartmentService departmentService;
    private final EmployeeService employeeService;

    public DepartmentController(DepartmentService departmentService, EmployeeService employeeService) {
        this.departmentService = departmentService;
        this.employeeService = employeeService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("nodes", departmentService.getTree());
        return "departments/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("departmentForm", new DepartmentForm());
        return prepareForm(model);
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("departmentForm", departmentService.toForm(id));
        return prepareForm(model);
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("departmentForm") DepartmentForm form, BindingResult result,
                       Model model, RedirectAttributes redirect) {
        if (!result.hasErrors()) {
            try {
                departmentService.save(form);
                redirect.addFlashAttribute("successMessage", "Departman kaydedildi: " + form.getName());
                return "redirect:/departments";
            } catch (BusinessException ex) {
                result.reject("business", ex.getMessage());
            }
        }
        return prepareForm(model);
    }

    @PostMapping("/{id}/toggle")
    public String toggle(@PathVariable Long id, RedirectAttributes redirect) {
        departmentService.toggleActive(id);
        redirect.addFlashAttribute("successMessage", "Departman durumu güncellendi.");
        return "redirect:/departments";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        departmentService.delete(id);
        redirect.addFlashAttribute("successMessage", "Departman silindi.");
        return "redirect:/departments";
    }

    private String prepareForm(Model model) {
        model.addAttribute("nodes", departmentService.getTree());
        model.addAttribute("employees", employeeService.findActiveEmployees());
        return "departments/form";
    }
}

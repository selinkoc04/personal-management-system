package com.pms.web.controller;

import com.pms.dto.PositionForm;
import com.pms.exception.BusinessException;
import com.pms.service.DepartmentService;
import com.pms.service.PositionService;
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
@RequestMapping("/positions")
public class PositionController {

    private final PositionService positionService;
    private final DepartmentService departmentService;

    public PositionController(PositionService positionService, DepartmentService departmentService) {
        this.positionService = positionService;
        this.departmentService = departmentService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("positions", positionService.findAll());
        return "positions/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("positionForm", new PositionForm());
        return prepareForm(model);
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("positionForm", positionService.toForm(id));
        return prepareForm(model);
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("positionForm") PositionForm form, BindingResult result,
                       Model model, RedirectAttributes redirect) {
        if (!result.hasErrors()) {
            try {
                positionService.save(form);
                redirect.addFlashAttribute("successMessage", "Görev kaydedildi: " + form.getTitle());
                return "redirect:/positions";
            } catch (BusinessException ex) {
                result.reject("business", ex.getMessage());
            }
        }
        return prepareForm(model);
    }

    @PostMapping("/{id}/toggle")
    public String toggle(@PathVariable Long id, RedirectAttributes redirect) {
        positionService.toggleActive(id);
        redirect.addFlashAttribute("successMessage", "Görev durumu güncellendi.");
        return "redirect:/positions";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        positionService.delete(id);
        redirect.addFlashAttribute("successMessage", "Görev silindi.");
        return "redirect:/positions";
    }

    private String prepareForm(Model model) {
        model.addAttribute("departments", departmentService.findActive());
        return "positions/form";
    }
}

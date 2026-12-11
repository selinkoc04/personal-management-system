package com.pms.web.controller;

import com.pms.domain.Role;
import com.pms.dto.UserForm;
import com.pms.exception.BusinessException;
import com.pms.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Kullanıcı yönetimi (sadece ADMIN; SecurityConfig'te /users/** için tanımlı). */
@Controller
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("users", userService.findAll());
        return "users/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        UserForm form = new UserForm();
        form.setRole(Role.EMPLOYEE);
        model.addAttribute("userForm", form);
        return prepareForm(model);
    }

    @PostMapping("/new")
    public String create(@Valid @ModelAttribute("userForm") UserForm form, BindingResult result,
                         Model model, RedirectAttributes redirect) {
        if (!result.hasErrors()) {
            try {
                userService.create(form);
                redirect.addFlashAttribute("successMessage", "Kullanıcı oluşturuldu: " + form.getUsername());
                return "redirect:/users";
            } catch (BusinessException ex) {
                result.reject("business", ex.getMessage());
            }
        }
        return prepareForm(model);
    }

    @PostMapping("/{id}/toggle")
    public String toggle(@PathVariable Long id, RedirectAttributes redirect) {
        userService.toggleEnabled(id);
        redirect.addFlashAttribute("successMessage", "Kullanıcı durumu güncellendi.");
        return "redirect:/users";
    }

    @PostMapping("/{id}/reset-password")
    public String resetPassword(@PathVariable Long id, @RequestParam String newPassword, RedirectAttributes redirect) {
        userService.resetPassword(id, newPassword);
        redirect.addFlashAttribute("successMessage", "Parola sıfırlandı.");
        return "redirect:/users";
    }

    private String prepareForm(Model model) {
        model.addAttribute("roles", Role.values());
        model.addAttribute("employees", userService.employeesWithoutAccount());
        return "users/form";
    }
}

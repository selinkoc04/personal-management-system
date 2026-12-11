package com.pms.web.controller;

import com.pms.domain.AppUser;
import com.pms.domain.Employee;
import com.pms.exception.BusinessException;
import com.pms.exception.NotFoundException;
import com.pms.service.EmployeeService;
import com.pms.service.LeaveService;
import com.pms.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.Clock;
import java.time.LocalDate;

/** Giriş yapan kullanıcının kendi bilgileri (tüm roller erişebilir). */
@Controller
@RequestMapping("/profile")
public class ProfileController {

    private final UserService userService;
    private final EmployeeService employeeService;
    private final LeaveService leaveService;
    private final Clock clock;

    public ProfileController(UserService userService, EmployeeService employeeService,
                             LeaveService leaveService, Clock clock) {
        this.userService = userService;
        this.employeeService = employeeService;
        this.leaveService = leaveService;
        this.clock = clock;
    }

    @GetMapping
    public String profile(Authentication authentication, Model model) {
        AppUser user = userService.findByUsername(authentication.getName())
                .orElseThrow(() -> new NotFoundException("Kullanıcı bulunamadı"));
        model.addAttribute("user", user);
        if (user.getEmployee() != null) {
            Long employeeId = user.getEmployee().getId();
            Employee employee = employeeService.getById(employeeId);
            model.addAttribute("employee", employee);
            model.addAttribute("history", employeeService.getAssignmentHistory(employeeId));
            model.addAttribute("leaves", leaveService.findByEmployee(employeeId));
            model.addAttribute("balance", leaveService.getAnnualBalance(employeeId, LocalDate.now(clock).getYear()));
        }
        return "profile/index";
    }

    @PostMapping("/password")
    public String changePassword(Authentication authentication,
                                 @RequestParam String currentPassword,
                                 @RequestParam String newPassword,
                                 @RequestParam String confirmPassword,
                                 RedirectAttributes redirect) {
        if (!newPassword.equals(confirmPassword)) {
            redirect.addFlashAttribute("errorMessage", "Yeni parola ile tekrarı eşleşmiyor.");
            return "redirect:/profile";
        }
        try {
            userService.changePassword(authentication.getName(), currentPassword, newPassword);
            redirect.addFlashAttribute("successMessage", "Parolanız değiştirildi.");
        } catch (BusinessException ex) {
            redirect.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/profile";
    }
}

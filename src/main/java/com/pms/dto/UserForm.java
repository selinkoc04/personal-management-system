package com.pms.dto;

import com.pms.domain.Role;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class UserForm {

    @NotBlank(message = "Kullanıcı adı zorunludur")
    @Size(min = 3, max = 50, message = "Kullanıcı adı 3-50 karakter olmalıdır")
    @Pattern(regexp = "^[a-zA-Z0-9._-]*$", message = "Kullanıcı adı sadece harf, rakam, '.', '_' ve '-' içerebilir")
    private String username;

    @NotBlank(message = "Parola zorunludur")
    @Size(min = 6, max = 100, message = "Parola en az 6 karakter olmalıdır")
    private String password;

    @NotNull(message = "Rol seçiniz")
    private Role role;

    private Long employeeId;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public Long getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(Long employeeId) {
        this.employeeId = employeeId;
    }
}

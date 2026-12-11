package com.pms.service;

import com.pms.domain.AppUser;
import com.pms.domain.Employee;
import com.pms.dto.UserForm;

import java.util.List;
import java.util.Optional;

public interface UserService {

    List<AppUser> findAll();

    Optional<AppUser> findByUsername(String username);

    AppUser create(UserForm form);

    void toggleEnabled(Long id);

    void resetPassword(Long id, String newPassword);

    /** Kullanıcının kendi parolasını değiştirmesi (mevcut parola doğrulanır). */
    void changePassword(String username, String currentPassword, String newPassword);

    void disableUserOfEmployee(Long employeeId);

    void recordLogin(String username);

    List<Employee> employeesWithoutAccount();
}

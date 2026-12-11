package com.pms.event;

import com.pms.service.UserService;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Personel ayrıldığında sistem hesabını pasifleştirir.
 * TerminationService, UserService'e doğrudan bağımlı değildir; aradaki bağı bu olay kurar.
 */
@Component
public class TerminationEventListener {

    private final UserService userService;

    public TerminationEventListener(UserService userService) {
        this.userService = userService;
    }

    @EventListener
    public void onEmployeeTerminated(EmployeeTerminatedEvent event) {
        userService.disableUserOfEmployee(event.employeeId());
    }
}

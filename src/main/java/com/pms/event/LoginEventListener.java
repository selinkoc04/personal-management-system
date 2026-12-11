package com.pms.event;

import com.pms.service.UserService;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.stereotype.Component;

/**
 * Spring Security'nin yayınladığı başarılı giriş olayını dinleyip son giriş zamanını kaydeder.
 * Kendi olaylarımız gibi, framework'ün olayları da aynı mekanizma ile dinlenebilir.
 */
@Component
public class LoginEventListener {

    private final UserService userService;

    public LoginEventListener(UserService userService) {
        this.userService = userService;
    }

    @EventListener
    public void onLoginSuccess(AuthenticationSuccessEvent event) {
        userService.recordLogin(event.getAuthentication().getName());
    }
}

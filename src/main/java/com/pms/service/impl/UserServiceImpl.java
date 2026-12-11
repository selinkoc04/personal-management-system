package com.pms.service.impl;

import com.pms.domain.AppUser;
import com.pms.domain.AuditAction;
import com.pms.domain.Employee;
import com.pms.domain.EmploymentStatus;
import com.pms.domain.Role;
import com.pms.dto.UserForm;
import com.pms.event.EntityChangedEvent;
import com.pms.exception.BusinessException;
import com.pms.exception.NotFoundException;
import com.pms.repository.AppUserRepository;
import com.pms.repository.EmployeeRepository;
import com.pms.service.CurrentUserProvider;
import com.pms.service.UserService;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Kullanıcı hesabı işlemleri. {@link PasswordEncoder}, AppConfig'te {@code @Bean} ile tanımlanıp
 * buraya enjekte edilir; servis hangi özetleme algoritmasının kullanıldığını bilmez.
 */
@Service
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {

    private static final String ENTITY = "Kullanıcı";

    private final AppUserRepository userRepository;
    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;
    private final CurrentUserProvider currentUserProvider;
    private final ApplicationEventPublisher eventPublisher;
    private final Clock clock;

    public UserServiceImpl(AppUserRepository userRepository,
                           EmployeeRepository employeeRepository,
                           PasswordEncoder passwordEncoder,
                           CurrentUserProvider currentUserProvider,
                           ApplicationEventPublisher eventPublisher,
                           Clock clock) {
        this.userRepository = userRepository;
        this.employeeRepository = employeeRepository;
        this.passwordEncoder = passwordEncoder;
        this.currentUserProvider = currentUserProvider;
        this.eventPublisher = eventPublisher;
        this.clock = clock;
    }

    @Override
    public List<AppUser> findAll() {
        return userRepository.findAll(Sort.by("username"));
    }

    @Override
    public Optional<AppUser> findByUsername(String username) {
        return userRepository.findByUsernameIgnoreCase(username);
    }

    @Override
    @Transactional
    public AppUser create(UserForm form) {
        String username = form.getUsername().trim().toLowerCase();
        if (userRepository.existsByUsernameIgnoreCase(username)) {
            throw new BusinessException("Bu kullanıcı adı zaten kullanılıyor: " + username);
        }
        Employee employee = null;
        if (form.getEmployeeId() != null) {
            employee = employeeRepository.findWithDetailsByIdAndDeletedFalse(form.getEmployeeId())
                    .orElseThrow(() -> NotFoundException.of("Personel", form.getEmployeeId()));
            if (!employee.isActive()) {
                throw new BusinessException("Ayrılmış personel için hesap açılamaz.");
            }
            if (userRepository.existsByEmployeeId(employee.getId())) {
                throw new BusinessException("Bu personelin zaten bir kullanıcı hesabı var.");
            }
        } else if (form.getRole() == Role.EMPLOYEE) {
            throw new BusinessException("Personel rolündeki hesaplar bir personel kaydına bağlanmalıdır.");
        }

        AppUser user = new AppUser();
        user.setUsername(username);
        user.setPasswordHash(passwordEncoder.encode(form.getPassword()));
        user.setRole(form.getRole());
        user.setEmployee(employee);
        user.setEnabled(true);
        AppUser saved = userRepository.save(user);
        eventPublisher.publishEvent(new EntityChangedEvent(ENTITY, saved.getId(), AuditAction.CREATE,
                "Kullanıcı oluşturuldu: " + username + " (" + form.getRole().getLabel() + ")"));
        return saved;
    }

    @Override
    @Transactional
    public void toggleEnabled(Long id) {
        AppUser user = userRepository.findById(id).orElseThrow(() -> NotFoundException.of(ENTITY, id));
        if (currentUserProvider.currentUsername().filter(user.getUsername()::equalsIgnoreCase).isPresent()) {
            throw new BusinessException("Kendi hesabınızı pasif yapamazsınız.");
        }
        user.setEnabled(!user.isEnabled());
        eventPublisher.publishEvent(new EntityChangedEvent(ENTITY, id, AuditAction.STATUS_CHANGE,
                user.getUsername() + (user.isEnabled() ? " hesabı aktif yapıldı" : " hesabı pasif yapıldı")));
    }

    @Override
    @Transactional
    public void resetPassword(Long id, String newPassword) {
        if (newPassword == null || newPassword.length() < 6) {
            throw new BusinessException("Parola en az 6 karakter olmalıdır.");
        }
        AppUser user = userRepository.findById(id).orElseThrow(() -> NotFoundException.of(ENTITY, id));
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        eventPublisher.publishEvent(new EntityChangedEvent(ENTITY, id, AuditAction.UPDATE,
                user.getUsername() + " kullanıcısının parolası sıfırlandı"));
    }

    @Override
    @Transactional
    public void changePassword(String username, String currentPassword, String newPassword) {
        AppUser user = userRepository.findByUsernameIgnoreCase(username)
                .orElseThrow(() -> new NotFoundException("Kullanıcı bulunamadı: " + username));
        if (!passwordEncoder.matches(currentPassword, user.getPasswordHash())) {
            throw new BusinessException("Mevcut parola hatalı.");
        }
        if (newPassword == null || newPassword.length() < 6) {
            throw new BusinessException("Yeni parola en az 6 karakter olmalıdır.");
        }
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        eventPublisher.publishEvent(new EntityChangedEvent(ENTITY, user.getId(), AuditAction.UPDATE,
                user.getUsername() + " parolasını değiştirdi"));
    }

    @Override
    @Transactional
    public void disableUserOfEmployee(Long employeeId) {
        userRepository.findByEmployeeId(employeeId).filter(AppUser::isEnabled).ifPresent(user -> {
            user.setEnabled(false);
            eventPublisher.publishEvent(new EntityChangedEvent(ENTITY, user.getId(), AuditAction.STATUS_CHANGE,
                    user.getUsername() + " hesabı personel ayrılışı nedeniyle pasif yapıldı"));
        });
    }

    @Override
    @Transactional
    public void recordLogin(String username) {
        userRepository.findByUsernameIgnoreCase(username)
                .ifPresent(user -> user.setLastLoginAt(LocalDateTime.now(clock)));
    }

    @Override
    public List<Employee> employeesWithoutAccount() {
        Set<Long> withAccount = userRepository.findAll(Sort.unsorted()).stream()
                .filter(u -> u.getEmployee() != null)
                .map(u -> u.getEmployee().getId())
                .collect(Collectors.toSet());
        return employeeRepository.findByDeletedFalseAndStatusOrderByFirstNameAscLastNameAsc(
                        EmploymentStatus.ACTIVE).stream()
                .filter(e -> !withAccount.contains(e.getId()))
                .toList();
    }
}

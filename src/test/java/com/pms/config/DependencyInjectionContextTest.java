package com.pms.config;

import com.pms.domain.LeaveType;
import com.pms.service.FileStorageService;
import com.pms.service.leave.FixedEntitlementLeavePolicy;
import com.pms.service.leave.LeavePolicy;
import com.pms.service.leave.LeavePolicyRegistry;
import com.pms.service.notification.FakeMailNotificationService;
import com.pms.service.notification.LogNotificationService;
import com.pms.service.notification.NotificationService;
import com.pms.service.notification.SmtpMailNotificationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.ActiveProfiles;

import java.time.Clock;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Gerçek IoC container'ı başlatıp bean bağlantılarını (wiring) doğrular.
 * Not: Test sınıflarında constructor yerine alan (field) enjeksiyonu kullanmak yaygın ve kabul görmüş bir pratiktir.
 */
@SpringBootTest
@ActiveProfiles("test")
class DependencyInjectionContextTest {

    @Autowired
    private ApplicationContext context;

    @Autowired
    private NotificationService defaultNotifier;

    @Autowired
    @Qualifier("mail")
    private NotificationService mailNotifier;

    @Autowired
    private List<LeavePolicy> allPolicies;

    @Autowired
    private LeavePolicyRegistry registry;

    @Test
    void primaryBeanIsInjectedWhenNoQualifierIsGiven() {
        assertThat(defaultNotifier).isInstanceOf(LogNotificationService.class);
    }

    @Test
    void qualifierAndProfileSelectFakeMailOutsideProd() {
        assertThat(mailNotifier).isInstanceOf(FakeMailNotificationService.class);
        assertThat(context.getBeanNamesForType(SmtpMailNotificationService.class)).isEmpty();
    }

    @Test
    void listInjectionCollectsComponentAndBeanMethodPolicies() {
        assertThat(allPolicies).hasSize(LeaveType.values().length);
        assertThat(allPolicies).filteredOn(p -> p instanceof FixedEntitlementLeavePolicy).hasSize(3);
        assertThat(registry.get(LeaveType.PATERNITY)).isInstanceOf(FixedEntitlementLeavePolicy.class);
    }

    @Test
    void beansAreSingletonsByDefault() {
        assertThat(context.getBean(Clock.class)).isSameAs(context.getBean(Clock.class));
        assertThat(context.getBean(FileStorageService.class)).isSameAs(context.getBean(FileStorageService.class));
    }

    @Test
    void configurationPropertiesAreBoundFromYaml() {
        PmsProperties properties = context.getBean(PmsProperties.class);
        assertThat(properties.leave().annualTiers()).hasSize(3);
        assertThat(properties.demoData().enabled()).isFalse(); // test profili kapatır
    }
}

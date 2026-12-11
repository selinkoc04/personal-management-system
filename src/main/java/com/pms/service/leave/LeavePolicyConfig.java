package com.pms.service.leave;

import com.pms.config.PmsProperties;
import com.pms.domain.Gender;
import com.pms.domain.LeaveType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * DI örneği - <b>Aynı sınıftan birden çok bean</b>: {@link FixedEntitlementLeavePolicy} sınıfından
 * farklı parametrelerle üç bean üretilir. Metot parametreleri ({@code WorkingDayCalculator},
 * {@code PmsProperties}) container tarafından otomatik enjekte edilir.
 * Bu üç bean de {@code LeavePolicy} tipinde olduğu için LeavePolicyRegistry'deki listeye eklenir.
 */
@Configuration
public class LeavePolicyConfig {

    @Bean
    public LeavePolicy marriageLeavePolicy(WorkingDayCalculator calculator, PmsProperties properties) {
        return new FixedEntitlementLeavePolicy(LeaveType.MARRIAGE, properties.leave().marriageDays(), null, calculator);
    }

    @Bean
    public LeavePolicy paternityLeavePolicy(WorkingDayCalculator calculator, PmsProperties properties) {
        return new FixedEntitlementLeavePolicy(LeaveType.PATERNITY, properties.leave().paternityDays(), Gender.MALE, calculator);
    }

    @Bean
    public LeavePolicy bereavementLeavePolicy(WorkingDayCalculator calculator, PmsProperties properties) {
        return new FixedEntitlementLeavePolicy(LeaveType.BEREAVEMENT, properties.leave().bereavementDays(), null, calculator);
    }
}

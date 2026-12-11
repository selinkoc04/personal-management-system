package com.pms.service.leave;

import com.pms.domain.LeaveType;
import com.pms.exception.BusinessException;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Tüm {@link LeavePolicy} bean'lerini izin türüne göre eşleyen kayıt defteri.
 *
 * <p>DI örneği: Constructor'daki {@code List<LeavePolicy>} parametresine Spring,
 * container'daki TÜM LeavePolicy bean'lerini (5 adet @Component + 3 adet @Bean) koyar.
 * Uygulama açılırken her izin türü için tam bir politika olup olmadığı kontrol edilir.
 */
@Component
public class LeavePolicyRegistry {

    private final Map<LeaveType, LeavePolicy> policies = new EnumMap<>(LeaveType.class);

    public LeavePolicyRegistry(List<LeavePolicy> policyBeans) {
        for (LeavePolicy policy : policyBeans) {
            LeavePolicy previous = policies.put(policy.leaveType(), policy);
            if (previous != null) {
                throw new IllegalStateException(policy.leaveType() + " için birden fazla LeavePolicy tanımlı: "
                        + previous.getClass().getSimpleName() + ", " + policy.getClass().getSimpleName());
            }
        }
        List<LeaveType> missing = Arrays.stream(LeaveType.values()).filter(t -> !policies.containsKey(t)).toList();
        if (!missing.isEmpty()) {
            throw new IllegalStateException("Şu izin türleri için LeavePolicy tanımlı değil: " + missing);
        }
    }

    public LeavePolicy get(LeaveType type) {
        LeavePolicy policy = policies.get(type);
        if (policy == null) {
            throw new BusinessException("Desteklenmeyen izin türü: " + type);
        }
        return policy;
    }

    public Map<LeaveType, LeavePolicy> all() {
        return Collections.unmodifiableMap(policies);
    }
}

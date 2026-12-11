package com.pms.service.leave;

import com.pms.domain.Employee;
import com.pms.domain.LeaveType;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LeavePolicyRegistryTest {

    @Test
    void failsFastWhenALeaveTypeHasNoPolicy() {
        List<LeavePolicy> onlyOne = List.of(new StubPolicy(LeaveType.ANNUAL));

        assertThatThrownBy(() -> new LeavePolicyRegistry(onlyOne))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("tanımlı değil");
    }

    @Test
    void failsFastOnDuplicatePolicies() {
        List<LeavePolicy> policies = allPolicies();
        policies.add(new StubPolicy(LeaveType.SICK));

        assertThatThrownBy(() -> new LeavePolicyRegistry(policies))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("birden fazla");
    }

    @Test
    void returnsPolicyByType() {
        LeavePolicyRegistry registry = new LeavePolicyRegistry(allPolicies());

        assertThat(registry.get(LeaveType.MATERNITY).leaveType()).isEqualTo(LeaveType.MATERNITY);
        assertThat(registry.all()).hasSize(LeaveType.values().length);
    }

    private static List<LeavePolicy> allPolicies() {
        List<LeavePolicy> list = new ArrayList<>();
        for (LeaveType type : LeaveType.values()) {
            list.add(new StubPolicy(type));
        }
        return list;
    }

    private record StubPolicy(LeaveType leaveType) implements LeavePolicy {
        @Override
        public int calculateDays(LocalDate startDate, LocalDate endDate) {
            return 1;
        }

        @Override
        public void validate(Employee employee, LocalDate startDate, LocalDate endDate, int dayCount) {
        }

        @Override
        public String ruleDescription() {
            return "";
        }
    }
}

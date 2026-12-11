package com.pms.config;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class PmsPropertiesTest {

    private final PmsProperties.Leave leave = new PmsProperties.Leave(
            List.of(new PmsProperties.AnnualTier(1, 14), new PmsProperties.AnnualTier(5, 20),
                    new PmsProperties.AnnualTier(15, 26)),
            5, 3, 5, 3, 112);

    @Test
    void annualEntitlementFollowsSeniorityTiers() {
        assertThat(leave.annualEntitlementFor(0)).isZero();
        assertThat(leave.annualEntitlementFor(1)).isEqualTo(14);
        assertThat(leave.annualEntitlementFor(4)).isEqualTo(14);
        assertThat(leave.annualEntitlementFor(5)).isEqualTo(20);
        assertThat(leave.annualEntitlementFor(14)).isEqualTo(20);
        assertThat(leave.annualEntitlementFor(15)).isEqualTo(26);
        assertThat(leave.annualEntitlementFor(30)).isEqualTo(26);
    }
}

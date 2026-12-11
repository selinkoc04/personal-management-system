package com.pms.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.util.Comparator;
import java.util.List;

/**
 * application.yml içindeki {@code pms.*} ayarlarını tip güvenli şekilde tutar.
 *
 * <p>DI örneği: Bu sınıf {@code @ConfigurationProperties} ile bir bean olarak oluşturulur ve
 * ihtiyaç duyan sınıflara (ör. izin politikaları, dosya depolama servisi) constructor üzerinden
 * enjekte edilir. Böylece sınıflar ayarları dosyadan kendileri okumak zorunda kalmaz;
 * testlerde de istenen değerlerle kolayca oluşturulabilir.
 */
@Validated
@ConfigurationProperties(prefix = "pms")
public record PmsProperties(
        @NotBlank String companyName,
        @NotBlank String hrEmail,
        @Valid @NotNull Storage storage,
        @Valid @NotNull DemoData demoData,
        @Valid @NotNull Leave leave) {

    public record Storage(@NotBlank String uploadDir) {
    }

    public record DemoData(boolean enabled) {
    }

    public record Leave(
            @NotEmpty List<@Valid AnnualTier> annualTiers,
            @Min(0) int excuseMaxDaysPerYear,
            @Min(0) int marriageDays,
            @Min(0) int paternityDays,
            @Min(0) int bereavementDays,
            @Min(0) int maternityDays) {

        /** Kıdem yılına göre yıllık izin hakkı. 1 yılını doldurmamış personelin hakkı 0'dır. */
        public int annualEntitlementFor(int seniorityYears) {
            return annualTiers.stream()
                    .filter(tier -> seniorityYears >= tier.minYears())
                    .max(Comparator.comparingInt(AnnualTier::minYears))
                    .map(AnnualTier::days)
                    .orElse(0);
        }
    }

    public record AnnualTier(@Min(0) int minYears, @Min(0) int days) {
    }
}

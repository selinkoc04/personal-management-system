package com.pms.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.i18n.FixedLocaleResolver;

import java.time.Clock;
import java.time.ZoneId;
import java.util.Locale;

/**
 * Elle tanımlanan bean'ler ({@code @Configuration} + {@code @Bean}).
 *
 * <p>Kendi yazmadığımız sınıfların (ör. {@code java.time.Clock}, {@code BCryptPasswordEncoder})
 * üzerine {@code @Component} koyamayız. Bu yüzden onları bir {@code @Bean} metodu ile üretip
 * container'a veririz. Container bu metodu bir kez çağırır (singleton) ve dönen nesneyi
 * ihtiyacı olan her sınıfa enjekte eder.
 */
@Configuration
public class AppConfig {

    public static final ZoneId ZONE = ZoneId.of("Europe/Istanbul");
    public static final Locale TURKISH = Locale.forLanguageTag("tr-TR");

    /**
     * "Bugün" bilgisini doğrudan {@code LocalDate.now()} ile almak yerine enjekte edilen
     * bir {@link Clock} üzerinden alıyoruz. Böylece testlerde sabit bir tarih verilebilir
     * (bkz. LeaveServiceImplTest).
     */
    @Bean
    public Clock clock() {
        return Clock.system(ZONE);
    }

    /** Parolaları BCrypt ile özetler. SecurityConfig ve UserServiceImpl bu bean'i kullanır. */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Arayüz sadece Türkçe olduğu için tarayıcının dil ayarından bağımsız olarak Türkçe yerel ayar
     * kullanılır (ör. ay adları "Aralık" olarak gösterilir). Spring MVC bu bean'i
     * "localeResolver" adıyla arar; bean adı bu yüzden önemlidir.
     */
    @Bean
    public LocaleResolver localeResolver() {
        return new FixedLocaleResolver(TURKISH);
    }
}

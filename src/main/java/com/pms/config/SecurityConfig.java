package com.pms.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;

/**
 * Güvenlik ayarları. İki ayrı filtre zinciri tanımlanır:
 * <ol>
 *   <li>REST API ({@code /api/**}): HTTP Basic, oturumsuz (stateless), sadece ADMIN ve HR,</li>
 *   <li>Web arayüzü: form ile giriş, URL bazlı rol kontrolü.</li>
 * </ol>
 * Kullanıcılar {@code AppUserDetailsService} bean'i üzerinden, parolalar ise
 * AppConfig'teki {@code PasswordEncoder} bean'i ile doğrulanır. Spring Security bu iki bean'i
 * container'da kendisi bulur; burada ayrıca bağlamaya gerek yoktur.
 */
@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    @Order(1)
    public SecurityFilterChain apiSecurityFilterChain(HttpSecurity http) throws Exception {
        http.securityMatcher("/api/**")
                .authorizeHttpRequests(auth -> auth.anyRequest().hasAnyRole("ADMIN", "HR"))
                .httpBasic(Customizer.withDefaults())
                .csrf(csrf -> csrf.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS));
        return http.build();
    }

    @Bean
    @Order(2)
    public SecurityFilterChain webSecurityFilterChain(HttpSecurity http) throws Exception {
        // H2 konsolu sadece "dev" profilinde açıktır (application-dev.yml)
        RequestMatcher h2Console = PathPatternRequestMatcher.withDefaults().matcher("/h2-console/**");
        http.authorizeHttpRequests(auth -> auth
                        .requestMatchers("/webjars/**", "/css/**", "/js/**", "/favicon.ico", "/login", "/error").permitAll()
                        .requestMatchers(h2Console).hasRole("ADMIN")
                        .requestMatchers("/users/**", "/audit-logs/**").hasRole("ADMIN")
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").hasAnyRole("ADMIN", "HR")
                        .requestMatchers("/", "/profile/**").authenticated()
                        .anyRequest().hasAnyRole("ADMIN", "HR"))
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/", true)
                        .permitAll())
                .logout(logout -> logout
                        .logoutSuccessUrl("/login?logout")
                        .permitAll())
                // H2 konsolu iframe kullandığı için aynı kaynaktan iframe'e izin verilir
                .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))
                .csrf(csrf -> csrf.ignoringRequestMatchers(h2Console));
        return http.build();
    }
}

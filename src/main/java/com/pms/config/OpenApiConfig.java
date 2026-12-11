package com.pms.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger UI (/swagger-ui.html) için API dokümantasyonu ayarları.
 * {@link PmsProperties} bean'i metot parametresi olarak enjekte edilir.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI pmsOpenApi(PmsProperties properties) {
        return new OpenAPI()
                .info(new Info()
                        .title("Personel Yönetim Sistemi API")
                        .version("1.0.0")
                        .description(properties.companyName() + " personel verilerine erişim için REST API. "
                                + "Kimlik doğrulama: HTTP Basic (ADMIN veya HR rolü)."))
                .components(new Components().addSecuritySchemes("basicAuth",
                        new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("basic")))
                .addSecurityItem(new SecurityRequirement().addList("basicAuth"));
    }
}

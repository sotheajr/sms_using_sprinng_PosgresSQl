package com.school.common.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * ការកំណត់ Swagger / OpenAPI Documentation ជាភាសាខ្មែរ
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        final String securitySchemeName = "BearerAuth";

        return new OpenAPI()
            .info(new Info()
                .title("ប្រព័ន្ធគ្រប់គ្រងសាលារៀន (School Management System - SMS) API")
                .description("ឯកសារជំនួយ API សម្រាប់ប្រព័ន្ធគ្រប់គ្រងសាលារៀន ជាមួយសុវត្ថិភាព JWT និង PostgreSQL Database")
                .version("1.0.0")
                .contact(new Contact().name("ក្រុមការងារបច្ចេកវិទ្យា SMS").email("support@school.com")))
            .addSecurityItem(new SecurityRequirement().addList(securitySchemeName))
            .components(new Components()
                .addSecuritySchemes(securitySchemeName,
                    new SecurityScheme()
                        .name(securitySchemeName)
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")));
    }
}

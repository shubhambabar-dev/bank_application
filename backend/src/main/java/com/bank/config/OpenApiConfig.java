package com.bank.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.security.*;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;

/**
 * OpenAPI configuration for Swagger UI documentation.
 * Configures JWT Bearer authentication for secured endpoints.
 */
@Configuration
public class OpenApiConfig {

    /**
     * Custom OpenAPI configuration with JWT Bearer authentication.
     */
    @Bean
    public OpenAPI customOpenAPI() {
        // Create security requirement for bearer auth
        SecurityRequirement securityRequirement = new SecurityRequirement();
        securityRequirement.addList("bearerAuth");

        List<SecurityRequirement> securityRequirements = new ArrayList<>();
        securityRequirements.add(securityRequirement);

        return new OpenAPI()
                .info(new Info()
                        .title("Bank Application API")
                        .description("Banking API with JWT authentication. " +
                                "Use the 'Authorize' button in Swagger UI to enter your Bearer token " +
                                "obtained from login. Format: Bearer <your_token>")
                        .version("1.0.0"))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Enter the Bearer token obtained from login")));
    }

    /**
     * Grouped API documentation for authentication endpoints.
     */
    @Bean
    public GroupedOpenApi authApi() {
        return GroupedOpenApi.builder()
                .group("Authentication")
                .pathsToMatch("/api/bank/auth/**")
                .build();
    }

    /**
     * Grouped API documentation for customer endpoints.
     */
    @Bean
    public GroupedOpenApi customerApi() {
        return GroupedOpenApi.builder()
                .group("Customer")
                .pathsToMatch("/api/bank/customer/**")
                .build();
    }

    /**
     * Grouped API documentation for admin endpoints.
     */
    @Bean
    public GroupedOpenApi adminApi() {
        return GroupedOpenApi.builder()
                .group("Admin")
                .pathsToMatch("/api/bank/admin/**")
                .build();
    }
}
package com.dalab.autoarchival;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
@EnableMethodSecurity // For @PreAuthorize annotations
@EnableAsync // If async operations are needed
// @EnableFeignClients // If this service will call other services via Feign
public class DaAutoarchivalApplication {

    public static void main(String[] args) {
        SpringApplication.run(DaAutoarchivalApplication.class, args);
    }

    @Bean
    public OpenAPI customOpenAPI(@Value("${spring.application.name:DALab AutoArchival Service}") String appName,
                               @Value("${spring.application.description:API for AutoArchival Service}") String appDescription,
                               @Value("${spring.application.version:0.0.1-SNAPSHOT}") String appVersion) {
        return new OpenAPI()
                .info(new Info()
                        .title(appName)
                        .version(appVersion)
                        .description(appDescription)
                        .termsOfService("http://swagger.io/terms/") // Placeholder
                        .license(new License().name("Apache 2.0").url("http://springdoc.org"))); // Placeholder
    }
} 
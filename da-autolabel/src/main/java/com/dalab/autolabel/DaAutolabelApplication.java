package com.dalab.autolabel;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

@SpringBootApplication
@EnableMethodSecurity // Enable method-level security (for @PreAuthorize)
@EnableAsync // Enable asynchronous method execution
public class DaAutolabelApplication {

    public static void main(String[] args) {
        SpringApplication.run(DaAutolabelApplication.class, args);
    }

    @Bean
    public OpenAPI customOpenAPI(@Value("${spring.application.name:DALab AutoLabel Service}") String appName,
                               @Value("${spring.application.description:API for AutoLabel Service}") String appDescription,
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
package com.dalab.catalog;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
// import org.springframework.cloud.client.discovery.EnableDiscoveryClient; // If using Spring Cloud Discovery
// import org.springframework.cloud.openfeign.EnableFeignClients; // If this service will call others via Feign

@SpringBootApplication
@ConfigurationPropertiesScan // Scans for @ConfigurationProperties beans
// @EnableDiscoveryClient // Uncomment if using Eureka, Consul, etc.
// @EnableFeignClients // Uncomment if this service needs to call other services
// @EntityScan(basePackages = {"com.dalab.catalog.model", "com.dalab.common.model"}) // Add common model packages if needed
public class DaCatalogApplication {

    public static void main(String[] args) {
        SpringApplication.run(DaCatalogApplication.class, args);
    }

} 
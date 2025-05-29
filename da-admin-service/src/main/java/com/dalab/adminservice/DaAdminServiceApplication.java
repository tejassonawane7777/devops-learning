package com.dalab.adminservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients // Important for enabling Feign clients
public class DaAdminServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(DaAdminServiceApplication.class, args);
    }

} 
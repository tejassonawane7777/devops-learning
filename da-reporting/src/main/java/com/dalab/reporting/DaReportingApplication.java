package com.dalab.reporting;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync; // For async email/slack sending
import org.springframework.scheduling.annotation.EnableScheduling; // If scheduled report generation is needed

@SpringBootApplication
@EnableScheduling // Optional: if reports are generated on a schedule
@EnableAsync // Optional: for non-blocking notification sending
public class DaReportingApplication {

    public static void main(String[] args) {
        SpringApplication.run(DaReportingApplication.class, args);
    }

} 
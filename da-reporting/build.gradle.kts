// da-reporting inherits common configuration from parent build.gradle.kts
// This build file adds reporting-specific dependencies

dependencies {
    // DA-Protos common entities and utilities
    implementation(project(":da-protos"))
    
    // Email and notification dependencies
    implementation("org.springframework.boot:spring-boot-starter-mail")
    implementation("com.slack.api:slack-api-client:1.38.0")
    
    // Additional dependencies specific to da-reporting
    implementation("org.springframework.cloud:spring-cloud-starter-openfeign:4.1.1")
}

// Configure main application class
configure<org.springframework.boot.gradle.dsl.SpringBootExtension> {
    mainClass.set("com.dalab.reporting.DaReportingApplication")
} 
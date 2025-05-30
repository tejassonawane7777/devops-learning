// da-autoarchival inherits common configuration from parent build.gradle.kts
// This build file adds autoarchival-specific dependencies

dependencies {
    // da-protos common entities and utilities
    implementation(project(":da-protos"))
    
    // Cloud Storage SDKs
    implementation("software.amazon.awssdk:s3:2.20.162")
    implementation("software.amazon.awssdk:glacier:2.20.162")
    implementation("com.azure:azure-storage-blob:12.23.0")
    implementation("com.google.cloud:google-cloud-storage:2.28.0")
    
    // Additional dependencies specific to da-autoarchival
    implementation("org.springframework.cloud:spring-cloud-starter-openfeign:4.1.1")
}

// Configure main application class
configure<org.springframework.boot.gradle.dsl.SpringBootExtension> {
    mainClass.set("com.dalab.autoarchival.DaAutoarchivalApplication")
} 
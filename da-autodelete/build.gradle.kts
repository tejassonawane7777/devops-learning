// da-autodelete inherits common configuration from parent build.gradle.kts
// This build file adds autodelete-specific dependencies

dependencies {
    // da-protos common entities and utilities
    implementation(project(":da-protos"))
    
    // Cloud Storage SDKs for deletion operations
    implementation("software.amazon.awssdk:s3:2.20.162")
    implementation("com.azure:azure-storage-blob:12.23.0")
    implementation("com.google.cloud:google-cloud-storage:2.28.0")
    
    // Additional dependencies specific to da-autodelete
    implementation("org.springframework.cloud:spring-cloud-starter-openfeign:4.1.1")
}

// Configure main application class
configure<org.springframework.boot.gradle.dsl.SpringBootExtension> {
    mainClass.set("com.dalab.autodelete.DaAutodeleteApplication")
} 
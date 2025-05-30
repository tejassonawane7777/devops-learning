// da-catalog inherits common configuration from parent build.gradle.kts
// This build file adds catalog-specific dependencies

dependencies {
    // Additional dependencies specific to da-catalog
    implementation("org.springframework.cloud:spring-cloud-starter-openfeign:4.1.1")
}

// Configure main application class
configure<org.springframework.boot.gradle.dsl.SpringBootExtension> {
    mainClass.set("com.dalab.catalog.DaCatalogApplication")
} 
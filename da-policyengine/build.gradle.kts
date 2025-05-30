// da-policyengine inherits common configuration from parent build.gradle.kts
// This build file adds policy-engine-specific dependencies

dependencies {
    // Easy Rules engine for policy evaluation
    implementation("org.jeasy:easy-rules-core:4.1.0")
    implementation("org.jeasy:easy-rules-mvel:4.1.0")
    
    // Additional dependencies specific to da-policyengine
    implementation("org.springframework.cloud:spring-cloud-starter-openfeign:4.1.1")
}

// Configure main application class
configure<org.springframework.boot.gradle.dsl.SpringBootExtension> {
    mainClass.set("com.dalab.policyengine.DaPolicyEngineApplication")
} 
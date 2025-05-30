plugins {
    id("org.springframework.boot") version "3.2.5" apply false
    id("io.spring.dependency-management") version "1.1.4" apply false
    id("org.jetbrains.kotlin.jvm") version "1.9.23" apply false
    id("com.google.protobuf") version "0.9.4" apply false
}

allprojects {
    group = "com.dalab"
    version = "0.0.1-SNAPSHOT"

    repositories {
        mavenCentral()
        maven { url = uri("https://packages.confluent.io/maven/") }
        maven { url = uri("https://maven.google.com") }
    }
}

subprojects {
    // Apply common plugins to all subprojects except da-protos (which is a library)
    if (name != "da-protos") {
        apply(plugin = "org.springframework.boot")
        apply(plugin = "io.spring.dependency-management")
        apply(plugin = "java")
        
        configure<JavaPluginExtension> {
            sourceCompatibility = JavaVersion.VERSION_21
            targetCompatibility = JavaVersion.VERSION_21
        }
        
        // Performance optimization for Java compilation
        tasks.withType<JavaCompile>().configureEach {
            options.isIncremental = true
            options.isFork = true
            options.forkOptions.jvmArgs?.addAll(listOf("-Xmx1g"))
        }
        
        dependencies {
            // Common dependencies for all microservices
            add("implementation", project(":da-protos"))
            add("implementation", "org.springframework.boot:spring-boot-starter-web")
            add("implementation", "org.springframework.boot:spring-boot-starter-data-jpa")
            add("implementation", "org.springframework.boot:spring-boot-starter-security")
            add("implementation", "org.springframework.boot:spring-boot-starter-oauth2-resource-server")
            add("implementation", "org.springframework.boot:spring-boot-starter-actuator")
            add("implementation", "org.springframework.boot:spring-boot-starter-validation")
            add("implementation", "org.springframework.kafka:spring-kafka")
            add("implementation", "org.springdoc:springdoc-openapi-starter-webmvc-ui:2.2.0")
            add("implementation", "org.mapstruct:mapstruct:1.5.5.Final")
            add("implementation", "io.confluent:kafka-protobuf-serializer:7.5.0")
            
            // Database
            add("runtimeOnly", "org.postgresql:postgresql")
            
            // Annotation processors
            add("compileOnly", "org.projectlombok:lombok")
            add("annotationProcessor", "org.projectlombok:lombok")
            add("annotationProcessor", "org.springframework.boot:spring-boot-configuration-processor")
            add("annotationProcessor", "org.mapstruct:mapstruct-processor:1.5.5.Final")
            add("annotationProcessor", "org.projectlombok:lombok-mapstruct-binding:0.2.0")
            
            // Test dependencies
            add("testImplementation", "org.springframework.boot:spring-boot-starter-test")
            add("testImplementation", "org.springframework.security:spring-security-test")
            add("testImplementation", "org.springframework.kafka:spring-kafka-test")
            add("testImplementation", "org.testcontainers:postgresql")
            add("testImplementation", "org.testcontainers:junit-jupiter")
        }
    }
    
    // Optimize test execution for parallel execution
    tasks.withType<Test>().configureEach {
        useJUnitPlatform()
        maxParallelForks = 2
        testLogging {
            events("passed", "skipped", "failed")
            exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
        }
        // JVM args for test execution
        jvmArgs("-Xmx512m", "-XX:+UseG1GC")
    }
    
    // Configure BootJar task for all Spring Boot projects
    if (name != "da-protos") {
        tasks.named<org.springframework.boot.gradle.tasks.bundling.BootJar>("bootJar") {
            archiveFileName.set("${project.name}.jar")
        }
    }
}

tasks.named<Wrapper>("wrapper") {
    gradleVersion = "8.7"
    distributionType = Wrapper.DistributionType.ALL
} 
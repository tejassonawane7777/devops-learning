plugins {
    `java-library`
    id("com.google.protobuf") version "0.9.4"
    id("org.springframework.boot") version "3.2.5" apply false
    id("io.spring.dependency-management") version "1.1.4"
}

java {
    sourceCompatibility = JavaVersion.VERSION_21
    targetCompatibility = JavaVersion.VERSION_21
}

dependencyManagement {
    imports {
        mavenBom(org.springframework.boot.gradle.plugin.SpringBootPlugin.BOM_COORDINATES)
    }
}

dependencies {
    // Protobuf dependencies
    api("com.google.protobuf:protobuf-java:3.25.3")
    api("com.google.protobuf:protobuf-java-util:3.25.3")
    
    // JPA and Database dependencies for common entities
    api("org.springframework.boot:spring-boot-starter-data-jpa")
    api("org.postgresql:postgresql")
    
    // Security dependencies for SecurityUtils
    api("org.springframework.boot:spring-boot-starter-security")
    api("org.springframework.boot:spring-boot-starter-oauth2-resource-server")
    
    // Validation
    api("org.springframework.boot:spring-boot-starter-validation")
    
    // JSON processing
    api("com.fasterxml.jackson.core:jackson-databind")
    api("com.fasterxml.jackson.core:jackson-annotations")
    api("com.fasterxml.jackson.datatype:jackson-datatype-jsr310")
    
    // Utilities
    api("org.apache.commons:commons-lang3")
    implementation("javax.annotation:javax.annotation-api:1.3.2")
    
    // Lombok for reducing boilerplate (optional but recommended)
    compileOnly("org.projectlombok:lombok")
    annotationProcessor("org.projectlombok:lombok")
    
    // Testing dependencies
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.testcontainers:postgresql")
    testImplementation("org.testcontainers:junit-jupiter")
}

protobuf {
    protoc {
        // The version of protoc must match protobuf-java. Or use a toolchain.
        artifact = "com.google.protobuf:protoc:3.25.3"
    }
    generateProtoTasks {
        all().forEach { task ->
            // Configure output for generated Java files
            task.builtins {
                java {
                    // Removed problematic option("annotate_code")
                }
            }
        }
    }
    // Specifies the directory where .proto files are located.
    sourceSets {
        main {
            proto {
                srcDir("src/main/proto")
            }
        }
    }
}

// Configure source sets for both proto and java
sourceSets {
    main {
        java {
            srcDirs("src/main/java", "build/generated/source/proto/main/java")
        }
        resources {
            srcDir("src/main/resources")
        }
    }
    test {
        java {
            srcDir("src/test/java")
        }
        resources {
            srcDir("src/test/resources")
        }
    }
}

// Ensure generated sources are cleaned
tasks.named("clean", Delete::class) {
    delete("build/generated")
}

// Exclude .proto files from being processed by the default resources task,
// as they are handled by the protobuf plugin.
tasks.withType<ProcessResources> {
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    exclude("**/*.proto")
}

// Configure compilation order
tasks.withType<JavaCompile> {
    dependsOn(tasks.named("generateProto"))
} 
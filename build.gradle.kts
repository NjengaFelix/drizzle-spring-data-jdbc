plugins {
    `java-library`
    `maven-publish`
    signing
}

group = "io.github.yourusername"
version = "1.0.0"

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
    withJavadocJar()
    withSourcesJar()
}

repositories {
    mavenCentral()
}

dependencies {
    // Provided dependencies (users bring their own versions)
    compileOnly("org.springframework:spring-jdbc:6.1.0")
    compileOnly("org.springframework.data:spring-data-jdbc:3.2.0")
    compileOnly("com.fasterxml.jackson.core:jackson-databind:2.15.3")
    compileOnly("com.fasterxml.jackson.core:jackson-annotations:2.15.3")
    compileOnly("org.slf4j:slf4j-api:2.0.9")

    // Optional dependencies
    compileOnly("jakarta.validation:jakarta.validation-api:3.0.2")

    // Test dependencies
    testImplementation("org.junit.jupiter:junit-jupiter:5.10.1")
    testImplementation("org.springframework:spring-test:6.1.0")
    testImplementation("org.springframework.data:spring-data-jdbc:3.2.0")
    testImplementation("org.mockito:mockito-core:5.7.0")
    testImplementation("com.fasterxml.jackson.core:jackson-databind:2.15.3")
    testImplementation("org.slf4j:slf4j-simple:2.0.9")
}

tasks.test {
    useJUnitPlatform()
}

publishing {
    publications {
        create<MavenPublication>("mavenJava") {
            from(components["java"])

            pom {
                name.set("Drizzle Filter API")
                description.set("Type-safe, injection-proof filter interpreter for Spring Boot + PostgreSQL")
                url.set("https://github.com/yourusername/drizzle-filter-api")

                licenses {
                    license {
                        name.set("MIT License")
                        url.set("https://opensource.org/licenses/MIT")
                    }
                }

                developers {
                    developer {
                        id.set("yourusername")
                        name.set("Your Name")
                        email.set("your.email@example.com")
                    }
                }

                scm {
                    connection.set("scm:git:git://github.com/yourusername/drizzle-filter-api.git")
                    developerConnection.set("scm:git:ssh://github.com:yourusername/drizzle-filter-api.git")
                    url.set("https://github.com/yourusername/drizzle-filter-api/tree/main")
                }
            }
        }
    }

    repositories {
        maven {
            name = "local"
            url = uri(layout.buildDirectory.dir("repo"))
        }
    }
}

signing {
    sign(publishing.publications["mavenJava"])
}

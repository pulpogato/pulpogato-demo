plugins {
    java
    alias(libs.plugins.spring.boot)
    alias(libs.plugins.spring.dependency.management)
    alias(libs.plugins.spotless)
}

val repo = providers.gradleProperty("repo").get()
val ghVersion = providers.gradleProperty("ghVersion").get()
val pulpogatoVersion = providers.gradleProperty("pulpogatoVersion").get()
val netflixDgsVersion = libs.versions.netflixDgs.get()

val pulpogatoGroup =
    when (repo) {
        "jitpack" -> "com.github.pulpogato.pulpogato"
        "central", "github" -> "io.github.pulpogato"
        else -> error("Unknown repo '$repo'. Use one of: central, github, jitpack.")
    }

group = "io.github.pulpogato"
version = "0.0.1-SNAPSHOT"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

repositories {
    mavenCentral()

    when (repo) {
        "jitpack" -> exclusiveContent {
            forRepository {
                maven {
                    url = uri("https://jitpack.io")
                }
            }
            filter {
                includeGroup(pulpogatoGroup)
            }
        }

        "github" -> exclusiveContent {
            forRepository {
                maven {
                    url = uri("https://maven.pkg.github.com/pulpogato/pulpogato")
                    credentials {
                        username = providers.gradleProperty("gpr.user").get()
                        password = providers.gradleProperty("gpr.key").get()
                    }
                }
            }
            filter {
                includeGroup(pulpogatoGroup)
            }
        }
    }
}

configurations.configureEach {
    resolutionStrategy.cacheChangingModulesFor(1, "hours")
}

println("Using repo: $repo, ghVersion: $ghVersion, pulpogatoGroup: $pulpogatoGroup, pulpogatoVersion: $pulpogatoVersion")

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("com.netflix.graphql.dgs:graphql-dgs-spring-graphql-starter")
    implementation("$pulpogatoGroup:pulpogato-rest-$ghVersion:$pulpogatoVersion")
    implementation("$pulpogatoGroup:pulpogato-graphql-$ghVersion:$pulpogatoVersion")

    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("com.netflix.graphql.dgs:graphql-dgs-spring-graphql-starter-test")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

dependencyManagement {
    imports {
        mavenBom("${libs.netflix.dgs.get()}")
    }
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
}

spotless {
    java {
        palantirJavaFormat()
    }
    yaml {
        prettier()
        target("**/*.yml")
        targetExclude("**/build/**", "**/node_modules/**")
    }
}

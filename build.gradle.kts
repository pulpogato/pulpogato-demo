plugins {
    java
    alias(libs.plugins.spring.boot)
    alias(libs.plugins.spring.dependency.management)
    alias(libs.plugins.spotless)
}

val repo = providers.gradleProperty("repo").get()
val netflixDgsVersion = libs.versions.netflixDgs.get()

val pulpogatoGroup = "io.github.pulpogato"
val jitpackGroup = "com.github.pulpogato.pulpogato"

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
        "jitpack" -> {
            exclusiveContent {
                forRepository {
                    maven {
                        url = uri("https://jitpack.io")
                    }
                }
                filter {
                    includeGroup(jitpackGroup)
                }
            }
        }

        "github" -> {
            exclusiveContent {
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
}

configurations.configureEach {
    resolutionStrategy.cacheChangingModulesFor(1, "hours")
    if (repo == "jitpack") {
        resolutionStrategy.eachDependency {
            if (requested.group == pulpogatoGroup) {
                useTarget(
                    mapOf(
                        "group" to jitpackGroup,
                        "name" to requested.name,
                        "version" to requested.version,
                    ),
                )
                because("JitPack publishes Pulpogato under $jitpackGroup")
            }
        }
    }
}

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("com.netflix.graphql.dgs:graphql-dgs-spring-graphql-starter")
    implementation(libs.pulpogato.rest)
    implementation(libs.pulpogato.graphql)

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
        prettier().npmInstallCache(".gradle/spotless-npm-cache")
        target("**/*.yml")
        targetExclude("**/build/**", "**/node_modules/**")
    }
    kotlinGradle {
        ktlint()
    }
}
plugins {
    alias(libs.plugins.kotlin) apply false
    alias(libs.plugins.spring.boot) apply false
    alias(libs.plugins.openapi) apply false
}

val catalog = libs

subprojects {
    apply(plugin = "org.jetbrains.kotlin.jvm")
    group = "org.deblock"
    version = "0.0.1-SNAPSHOT"

    repositories {
        mavenCentral()
    }

    extensions.configure<org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension> {
        jvmToolchain(21)
        compilerOptions {
            freeCompilerArgs.add("-Xjsr305=strict")
            allWarningsAsErrors.set(true)
        }
    }

    dependencies {
        "testImplementation"(platform(catalog.spring.bom))
        "testImplementation"(catalog.junit.jupiter)
        "testRuntimeOnly"(catalog.junit.launcher)
    }

    tasks.withType<Test>().configureEach {
        useJUnitPlatform()
    }
}

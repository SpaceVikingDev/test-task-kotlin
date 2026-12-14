plugins {
    alias(libs.plugins.kotlin)
    alias(libs.plugins.spring.boot)
    alias(libs.plugins.openapi)
}

dependencies {
    implementation(project(":deblock-flights-domain"))
    implementation(project(":deblock-flights-application"))
    implementation(platform(libs.spring.bom))
    implementation(libs.spring.web)
    implementation(libs.spring.actuator)
    implementation(libs.kotlin.reflect)
    implementation(libs.jackson.kotlin)

    testImplementation(testFixtures(project(":deblock-flights-domain")))
    testImplementation(libs.spring.boot.test)
    testImplementation(libs.spring.test)
    testImplementation(libs.wiremock)
}

tasks.bootJar {
    archiveFileName.set("deblock-flights.jar")
}

openApiGenerate {
    generatorName.set("kotlin-spring")
    inputSpec.set(rootProject.file("docs/openapi/deblock-flights-openapi.yaml").path)
    outputDir.set(layout.buildDirectory.dir("generated/openapi"))
    apiPackage.set("org.deblock.exercise.openapi")
    modelPackage.set("org.deblock.exercise.openapi.models")
    configOptions.set(
        mapOf(
            "interfaceOnly" to "true",
            "skipDefaultInterface" to "true",
            "useTags" to "true",
            "useSpringBoot3" to "true",
            "useBeanValidation" to "false",
            "documentationProvider" to "none",
            "annotationLibrary" to "none",
            "exceptionHandler" to "false",
            "generateJsonIncludeAnnotations" to "false",
            "generateJsonSetterNullsAnnotations" to "false",
            "hideGenerationTimestamp" to "true"
        )
    )
}

kotlin.sourceSets.main {
    kotlin.srcDir(layout.buildDirectory.dir("generated/openapi/src/main/kotlin"))
}

tasks.compileKotlin {
    dependsOn(tasks.openApiGenerate)
}

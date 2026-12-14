plugins {
    alias(libs.plugins.kotlin)
}

dependencies {
    implementation(project(":deblock-flights-domain"))
    testImplementation(testFixtures(project(":deblock-flights-domain")))
}

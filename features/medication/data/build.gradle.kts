plugins {
    id("project-java-library")
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.ktlint)
    alias(libs.plugins.detekt)
}

ktlint {
    version.set("1.7.1")
    android.set(true)
}

detekt {
    config.setFrom("$projectDir/../../../detekt.yml")
}

dependencies {
    implementation(projects.features.medication.domain)
    implementation(projects.features.names.domain)
    implementation(projects.architecture.domain)

    implementation(projects.datasource.source)

    testImplementation(libs.test.junit)
    testImplementation(libs.test.mockito.kotlin)
}

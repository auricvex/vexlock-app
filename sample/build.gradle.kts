plugins {
    id("auricvex.android.application")
    id("auricvex.hilt")
    alias(libs.plugins.detekt)
    alias(libs.plugins.ktlint)
}

android {
    namespace = "tech.auricvex.vexlock.sample"

    defaultConfig {
        applicationId = "tech.auricvex.vexlock.sample"
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
    }
}

dependencies {
    implementation(project(":library"))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.runner)
}

detekt {
    config.setFrom(files("../config/detekt/detekt.yml"))
    buildUponDefaultConfig = true
}

ktlint {
    android.set(true)
    filter {
        exclude("**/generated/**")
    }
}

// ktlint 1.5.0 still bundles logback 1.3.14, which Dependabot flags
// (8 alerts). Force the patched line; ktlint 1.5 runs on slf4j 2.x,
// which logback 1.5.x requires.
configurations.named("ktlint") {
    resolutionStrategy {
        force("ch.qos.logback:logback-classic:1.5.34", "ch.qos.logback:logback-core:1.5.34")
    }
}

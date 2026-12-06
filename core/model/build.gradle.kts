plugins {
    id("auricvex.jvm.library")
    alias(libs.plugins.ktlint)
    alias(libs.plugins.kotlin.serialization)
}
dependencies {
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.coroutines.android)
    testImplementation(libs.junit)
}

ktlint {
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

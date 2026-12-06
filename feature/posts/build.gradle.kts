// Transitive build-tooling dependencies, pinned to patched versions.
// Same pins as the root build.gradle.kts buildscript block - a
// subproject buildscript classpath does NOT inherit the root
// script, so each script that applies plugins needs its own copy.
// AGP, the Kotlin plugin and friends pull old versions of these
// libraries onto the script classpath, and Dependabot flags them.
// None of these ships in the AAR. Keep in step with the root block.
buildscript {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
    dependencies {
        classpath(libs.buildtool.guava)
        classpath(libs.buildtool.bcprov)
        classpath(libs.buildtool.bcpkix)
        classpath(libs.buildtool.jose4j)
        classpath(libs.buildtool.jdom2)
        classpath(libs.buildtool.commons.lang3)
        classpath(libs.buildtool.httpclient)
    }
}

plugins {
    id("auricvex.android.library.compose")
    alias(libs.plugins.detekt)
    alias(libs.plugins.ktlint)
    id("auricvex.hilt")
    alias(libs.plugins.kotlin.serialization)
}
android { namespace = "tech.auricvex.vexlock.feature.posts" }
dependencies {
    implementation(project(":core:model"))
    implementation(project(":core:data"))
    implementation(project(":core:ui"))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.hilt.navigation.compose)
    implementation(libs.coil.compose)
    implementation(libs.kotlinx.coroutines.android)
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.mockk)
    debugImplementation(libs.androidx.ui.tooling)
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.test.manifest)
}

detekt {
    config.setFrom(files("${rootProject.projectDir}/config/detekt/detekt.yml"))
    buildUponDefaultConfig = true
    parallel = true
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

plugins {
    `kotlin-dsl`
}

dependencies {
    // Plugin markers are pinned HERE, not in the version catalog:
    // Dependabot PRs that touch only libs.versions.toml do not change
    // the effective AGP / Compose versions. Move the AGP marker and
    // libs.versions.toml [versions] agp together.
    implementation("com.android.application:com.android.application.gradle.plugin:9.5.3")
    implementation("com.android.library:com.android.library.gradle.plugin:9.5.3")
    implementation("org.jetbrains.kotlin.plugin.compose:org.jetbrains.kotlin.plugin.compose.gradle.plugin:2.4.20")
    implementation("org.jetbrains.kotlin.android:org.jetbrains.kotlin.android.gradle.plugin:2.4.20")
    implementation("org.jetbrains.kotlin.jvm:org.jetbrains.kotlin.jvm.gradle.plugin:2.4.20")
    implementation("com.google.devtools.ksp:com.google.devtools.ksp.gradle.plugin:2.3.14")
    implementation("com.google.dagger.hilt.android:com.google.dagger.hilt.android.gradle.plugin:2.60.1")
}
// Keep in step with the pins in the root build.gradle.kts.
configurations.configureEach {
    resolutionStrategy {
        force(
            "com.google.guava:guava:33.7.2-jre",
            "org.bouncycastle:bcprov-jdk18on:1.85",
            "org.bouncycastle:bcpkix-jdk18on:1.85",
            "org.bitbucket.b_c:jose4j:0.9.6",
            "org.jdom:jdom2:2.0.6.1",
            "org.apache.commons:commons-lang3:3.18.0",
            "org.apache.httpcomponents:httpclient:4.5.14",
        )
    }
}

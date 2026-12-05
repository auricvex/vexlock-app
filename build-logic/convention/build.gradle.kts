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
}

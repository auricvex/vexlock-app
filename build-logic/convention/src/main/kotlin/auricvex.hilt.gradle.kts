plugins {
    id("com.google.devtools.ksp")
    id("com.google.dagger.hilt.android")
}
dependencies {
    add("implementation", "com.google.dagger:hilt-android:2.60.1")
    add("ksp", "com.google.dagger:hilt-compiler:2.60.1")
}

// Hilt 2.60.1 compiler stack (dagger-compiler, hilt-compiler, Room
// processing) pulls guava 33.6.0 onto the KSP processor classpath,
// which Dependabot flags (CVE-2026-102554, alert #16). Force the
// patched line on every configuration here; the processor classpath
// never ships in the app.
configurations.configureEach {
    resolutionStrategy {
        force("com.google.guava:guava:33.7.2-jre")
    }
}

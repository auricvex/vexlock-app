import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    // AGP 9 has Kotlin built in: never apply org.jetbrains.kotlin.android.
    id("com.android.library")
}

android {
    compileSdk = 37
    // Compose 1.13.1 needs 37.1+; compileSdk is an Int in AGP 9, the
    // minor version is a separate property and is NOT auto-picked.
    compileSdkMinor = 2
    // NDK is pinned HERE and in gradle/libs.versions.toml (ndk),
    // scripts/check-prereqs.sh, scripts/generate-bindings.sh, and the
    // sdkmanager lines of the CI workflows. Move them together.
    ndkVersion = "30.0.16248370"

    defaultConfig {
        minSdk = 24
        consumerProguardFiles("consumer-rules.pro")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlin {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
    }

    lint {
        warningsAsErrors = true
        // Version-nag checks: versions are pinned deliberately, and
        // Dependabot already reports newer ones.
        disable += "GradleDependency"
    }
}

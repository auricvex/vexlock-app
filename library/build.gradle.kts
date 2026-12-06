import org.gradle.api.publish.maven.MavenPublication
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputDirectory
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import org.gradle.process.ExecOperations
import java.io.File
import javax.inject.Inject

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
    // maven-publish FIRST: AGP only creates the singleVariant
    // publication if the publishing plugin is already applied when
    // the Android library plugin is applied (via the convention
    // plugin below). The other order silently publishes nothing.
    id("maven-publish")
    id("auricvex.android.library")
    alias(libs.plugins.detekt)
    alias(libs.plugins.ktlint)
}

android {
    namespace = "tech.auricvex.vexlock"

    publishing {
        singleVariant("release") {
            withSourcesJar()
            withJavadocJar()
        }
    }
}

// The Maven publication for the release variant. `from(components[...])`
// takes the AAR plus the sources and Javadoc jars that singleVariant
// (above) attached to the release component. Coordinates mirror the
// template identity: groupId is the Kotlin package, artifactId the
// kebab-case name (both renamed by scripts/rename.sh), version the
// Cargo version in the root Cargo.toml — move them together.
// afterEvaluate: AGP creates the `release` component when variants
// are created, so `components["release"]` does not exist yet at
// script-body time.
afterEvaluate {
    publishing {
        publications {
            create<MavenPublication>("release") {
                from(components["release"])
                groupId = "tech.auricvex.vexlock"
                artifactId = "vexlock-app"
                version = "0.1.0"
            }
        }
    }
}

dependencies {
    // The @aar form is required: the JNA AAR ships the native lib JNA
    // itself needs for each ABI.
    implementation(libs.jna) {
        artifact {
            type = "aar"
            extension = "aar"
        }
    }
}

// detekt and ktlint are applied per-module, never from a convention
// plugin or the root build file: either breaks configuration with
// NoClassDefFoundError for Kotlin Gradle plugin classes.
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

/**
 * Builds the Rust core for Android with cargo-ndk.
 *
 * The .so files land in `build/jniLibs/<abi>/` and are registered with
 * AGP through the Variant API (see below). They must NOT go into
 * `src/main/jniLibs`: a task output inside a source directory makes
 * Gradle fail validation with implicit-dependency errors, because the
 * AGP merge tasks also read that directory.
 * The build is deliberately unstripped:
 * UniFFI library-mode generation reads its interface metadata out of
 * the .so, and stripping removes it ("No UniFFI metadata found").
 */
abstract class CargoNdkBuildTask : DefaultTask() {
    @get:Inject
    abstract val execOperations: ExecOperations

    // Plain String, NOT an @InputDirectory: declaring a directory
    // that also holds other task outputs as a file input makes
    // Gradle fail validation with implicit-dependency errors.
    // Trade-off: an absolute-path @Input is never build-cache
    // relocatable. Accepted: the value is only a working directory
    // (the vexlock-core submodule root), and the real inputs
    // (crate dir, Cargo.toml, Cargo.lock) are declared below.
    @get:Input
    abstract val rootDir: Property<String>

    @get:InputDirectory
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val rustCrateDir: DirectoryProperty

    // The workspace manifests: bumping UniFFI or any other dependency
    // in the root Cargo.toml / Cargo.lock must invalidate the build,
    // or the AAR could ship a stale .so.
    @get:InputFile
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val workspaceCargoToml: RegularFileProperty

    @get:InputFile
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val cargoLock: RegularFileProperty

    @get:Input
    abstract val abis: ListProperty<String>

    @get:Input
    abstract val apiLevel: Property<Int>

    @get:Input
    abstract val ndkVersion: Property<String>

    @get:OutputDirectory
    abstract val jniLibsDir: DirectoryProperty

    // Where cargo lives. Prefer an explicit CARGO_HOME, then the rustup
    // default, then whatever is on PATH (distro cargo, custom
    // CARGO_HOME). Consulted only at execution time.
    private fun cargoBinary(): String {
        val candidates =
            listOfNotNull(
                System.getenv("CARGO_HOME")?.let { "$it/bin/cargo" },
                "${System.getProperty("user.home")}/.cargo/bin/cargo",
            )
        return candidates.firstOrNull { File(it).exists() } ?: "cargo"
    }

    @TaskAction
    fun build() {
        val home = System.getProperty("user.home")
        val androidHome = System.getenv("ANDROID_HOME") ?: "$home/Android/Sdk"
        val args = mutableListOf(cargoBinary(), "ndk")
        abis.get().forEach { abi -> args += listOf("-t", abi) }
        args +=
            listOf(
                "-P",
                apiLevel.get().toString(),
                "-o",
                jniLibsDir.get().asFile.absolutePath,
                "build",
                "-p",
                "vexlock-core",
                "--release",
                "--locked",
            )
        execOperations.exec {
            workingDir(rootDir.get())
            environment(
                mapOf(
                    "ANDROID_HOME" to androidHome,
                    "ANDROID_NDK_HOME" to "$androidHome/ndk/${ndkVersion.get()}",
                    "PATH" to "$home/.cargo/bin:${System.getenv("PATH")}",
                    // Belt and braces: the bindgen input must be unstripped.
                    "CARGO_PROFILE_RELEASE_STRIP" to "false",
                ),
            )
            commandLine(args)
        }
    }
}

/**
 * Generates the Kotlin bindings from the just-built x86_64 .so, in
 * library mode: the metadata is read straight out of the compiled
 * artifact, so the bindings can never describe a different version of
 * the Rust than the one being packaged. The x86_64 build is enough for
 * generation — the metadata is ABI-independent.
 */
abstract class GenerateUniffiBindingsTask : DefaultTask() {
    @get:Inject
    abstract val execOperations: ExecOperations

    // Plain String, NOT an @InputDirectory: see CargoNdkBuildTask.
    // Trade-off: an absolute-path @Input is never build-cache
    // relocatable. Accepted: the value is only a working directory
    // (the vexlock-core submodule root).
    @get:Input
    abstract val rootDir: Property<String>

    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val inputSo: RegularFileProperty

    @get:InputFile
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val uniffiToml: RegularFileProperty

    @get:OutputDirectory
    abstract val outputDir: DirectoryProperty

    // Where cargo lives. Prefer an explicit CARGO_HOME, then the rustup
    // default, then whatever is on PATH (distro cargo, custom
    // CARGO_HOME). Consulted only at execution time.
    private fun cargoBinary(): String {
        val candidates =
            listOfNotNull(
                System.getenv("CARGO_HOME")?.let { "$it/bin/cargo" },
                "${System.getProperty("user.home")}/.cargo/bin/cargo",
            )
        return candidates.firstOrNull { File(it).exists() } ?: "cargo"
    }

    @TaskAction
    fun generate() {
        val home = System.getProperty("user.home")
        execOperations.exec {
            workingDir(rootDir.get())
            environment("PATH", "$home/.cargo/bin:${System.getenv("PATH")}")
            commandLine(
                cargoBinary(),
                "run",
                "--release",
                "--locked",
                "-p",
                "vexlock-core",
                "--bin",
                "uniffi-bindgen",
                "--",
                "generate",
                "--library",
                inputSo.get().asFile.absolutePath,
                "--language",
                "kotlin",
                // NOTE: do NOT pass --config here. In UniFFI 0.33
                // --config expects a global config file; the per-crate
                // uniffi.toml is read automatically in library mode.
                "--no-format",
                "--out-dir",
                outputDir.get().asFile.absolutePath,
            )
        }
    }
}

val cargoNdkBuild =
    tasks.register<CargoNdkBuildTask>("cargoNdkBuild") {
        rootDir.set(
            layout.projectDirectory
                .dir("../rust/vexlock-core")
                .asFile.absolutePath,
        )
        rustCrateDir.set(layout.projectDirectory.dir("../rust/vexlock-core/crates/vexlock-core"))
        workspaceCargoToml.set(layout.projectDirectory.file("../rust/vexlock-core/Cargo.toml"))
        cargoLock.set(layout.projectDirectory.file("../rust/vexlock-core/Cargo.lock"))
        // v1 ships arm64-v8a + x86_64 (phones + emulator). Add armeabi-v7a
        // and x86 here to ship 32-bit as well; see README.md.
        abis.set(listOf("arm64-v8a", "x86_64"))
        apiLevel.set(24)
        ndkVersion.set(libs.versions.ndk.get())
        jniLibsDir.set(layout.buildDirectory.dir("jniLibs"))
    }

val generateUniffiBindings =
    tasks.register<GenerateUniffiBindingsTask>("generateUniffiBindings") {
        rootDir.set(
            layout.projectDirectory
                .dir("../rust/vexlock-core")
                .asFile.absolutePath,
        )
        inputSo.set(cargoNdkBuild.flatMap { it.jniLibsDir.file("x86_64/libvexlock_core.so") })
        uniffiToml.set(layout.projectDirectory.file("../rust/vexlock-core/crates/vexlock-core/uniffi.toml"))
        outputDir.set(layout.buildDirectory.dir("generated/uniffi"))
        dependsOn(cargoNdkBuild)
    }

// AGP 9 rejects a Provider in sourceSets.srcDir: generated code must be
// registered through the Variant API instead. This also carries the
// task dependency into the Kotlin compile tasks automatically, so no
// explicit preBuild wiring is needed.
androidComponents {
    onVariants { variant ->
        variant.sources.kotlin!!.addGeneratedSourceDirectory(
            generateUniffiBindings,
            GenerateUniffiBindingsTask::outputDir,
        )
        variant.sources.jniLibs!!.addGeneratedSourceDirectory(
            cargoNdkBuild,
            CargoNdkBuildTask::jniLibsDir,
        )
    }
}

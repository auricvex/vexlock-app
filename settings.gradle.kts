pluginManagement {
    includeBuild("build-logic")
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}
rootProject.name = "vexlock-app"
include(":library")
include(":app")
include(":core:model")
include(":core:ui")
include(":core:data")
include(":feature:vault")
include(":feature:auth")
include(":feature:settings")
include(":feature:generator")

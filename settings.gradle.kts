pluginManagement {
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

rootProject.name = "PointNSay"

// Pure JVM module: always included, buildable without the Android SDK.
include(":core")

// Android module: skip with -PpureOnly (e.g. CI or a machine without the SDK).
if (!providers.gradleProperty("pureOnly").isPresent) {
    include(":app")
}

pluginManagement {
    repositories {
        google()
        // Google's public Maven Central mirror avoids runner-wide Central rate limits.
        if (System.getenv("MEDIA_LINK_CI_CENTRAL_MIRROR") == "1") {
            maven { url = uri("https://maven-central.storage-download.googleapis.com/maven2/") }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        // Google's public Maven Central mirror avoids runner-wide Central rate limits.
        if (System.getenv("MEDIA_LINK_CI_CENTRAL_MIRROR") == "1") {
            maven { url = uri("https://maven-central.storage-download.googleapis.com/maven2/") }
        }
        mavenCentral()
    }
}

rootProject.name = "MediaLink"
include(":app")

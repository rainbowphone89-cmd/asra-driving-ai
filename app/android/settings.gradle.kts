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
        // Official Kakao Mobility repository. No KNSDK artifact is pinned in milestone 1.
        maven("https://devrepo.kakaomobility.com/repository/kakao-mobility-android-knsdk-public/")
    }
}

rootProject.name = "ASRA"
include(":app")

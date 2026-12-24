pluginManagement {
    repositories {
        // Local repository pre-fetched by tools/fetch_deps.py for build
        // environments where Java cannot reach the network. Harmless when
        // the folder does not exist (normal builds and CI).
        maven { url = uri("local-repo") }
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        maven { url = uri("local-repo") }
        google()
        mavenCentral()
    }
}
rootProject.name = "PockyVPS"
include(":app")

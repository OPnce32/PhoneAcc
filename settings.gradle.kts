pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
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

rootProject.name = "PhoneAcc"
include(
    ":app",
    ":core:design",
    ":core:voice",
    ":core:nlu",
    ":domain:actions",
    ":service:accessibility",
    ":service:overlay",
    ":feature:home",
    ":feature:scenes",
    ":data:settings"
)

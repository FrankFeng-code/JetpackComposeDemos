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

rootProject.name = "JetpackComposeDemos"

include(":demo01_hello_world")
include(":demo02_basic_widgets")
include(":demo03_custom_composable")
include(":demo04_state_edittext")
include(":demo05_state_hoisting")
include(":demo06_navigation")

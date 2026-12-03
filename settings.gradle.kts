pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
                maven { url = uri("https://jitpack.io") }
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
        maven { url = uri("https://jitpack.io") }
    }
}


//enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

rootProject.name = "Impuls Camera"
include(":app")
include(":domain")
include(":data")
include(":resources")
include(":splash")
include(":login_screen")
include(":list_cameras_screen")
include(":camera_screen")
//include(":download_install")
include(":download_install")

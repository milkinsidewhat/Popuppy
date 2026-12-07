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
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google {
            content {
                excludeGroupByRegex("com\\.google\\.android\\.gms.*")
                excludeGroupByRegex("com\\.google\\.firebase.*")
                excludeGroupByRegex("com\\.android\\.billingclient.*")
                excludeGroupByRegex("com\\.google\\.android\\.play.*")
                excludeGroupByRegex("com\\.google\\.mlkit.*")

            }
        }
        mavenCentral {
            content {
                excludeGroupByRegex("io\\.sentry.*")
                excludeGroupByRegex("ru\\.rustore\\..*")
                excludeGroupByRegex("com\\.huawei\\.hms.*")
                excludeGroupByRegex("com\\.(applovin|ironsource|unity3d\\.ads|bugsnag|datadoghq).*")
            }
        }

    }
}

rootProject.name = "Popuppy"
include(":app")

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
        google()
        mavenCentral()
    }
}

rootProject.name = "xcertplay"
include(":common")
include(":mobile")
include(":automotive")
include(":shared")
include(":maphost")
project(":maphost").projectDir = file("samples/maphost")
include(":home")
// Android Auto engine (AGPL-3.0, from DiAuto / Open Headunit).
include(":androidauto")
include(":androidauto-contract")
project(":androidauto-contract").projectDir = file("androidauto/contract")
include(":androidauto-libsu")
project(":androidauto-libsu").projectDir = file("androidauto/libsu-core")
project(":home").projectDir = file("samples/home")

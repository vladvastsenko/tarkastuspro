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
        exclusiveContent {
            forRepository {
                maven { url = uri("https://maven-central.storage-download.googleapis.com/maven2") }
            }
            filter {
                includeModule("org.reactivestreams", "reactive-streams")
                includeGroup("com.squareup.okhttp3")
                includeGroup("com.squareup.okio")
                // Resolve approved mirror POM parents and BOMs on the same host as test artifacts.
                includeModule("org.jetbrains.kotlinx", "kotlinx-coroutines-bom")
                includeModule("org.hamcrest", "hamcrest-parent")
                // Maven Central's primary endpoint intermittently returns missing POMs
                // for this Compose/Espresso instrumentation dependency chain.
                includeModule("org.jetbrains.kotlinx", "kotlinx-coroutines-test")
                includeModule("org.jetbrains.kotlinx", "kotlinx-coroutines-test-jvm")
                includeModule("com.squareup", "javawriter")
                includeModule("org.hamcrest", "hamcrest-library")
                includeModule("org.hamcrest", "hamcrest-integration")
            }
        }
        mavenCentral()
    }
}

rootProject.name = "TarkastusPro"
include(":app", ":tarkastus")

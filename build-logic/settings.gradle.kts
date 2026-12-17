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
  val androidGradlePluginVersion = "9.5.3"
  val kotlinGradlePluginVersion = "2.5.0"

  id("com.android.lint") version androidGradlePluginVersion apply false
  id("org.jetbrains.kotlin.plugin.assignment") version kotlinGradlePluginVersion apply false
  id("org.jetbrains.kotlin.jvm") version kotlinGradlePluginVersion apply false
  id("org.jetbrains.kotlin.plugin.sam.with.receiver") version kotlinGradlePluginVersion apply false
}

dependencyResolutionManagement {
  repositories {
    google {
      content {
        includeGroupByRegex("com\\.android.*")
        includeGroupByRegex("com\\.google.*")
        includeGroupByRegex("androidx.*")
      }
    }
    mavenCentral()
  }
  versionCatalogs {
    create("libs") {
      from(files("../gradle/libs.versions.toml"))
    }
  }
}

rootProject.name = "build-logic"

include(":convention")

pluginManagement {
    repositories {
        google()
        maven(url = "https://maven-central.storage-download.googleapis.com/maven2/")
        gradlePluginPortal()
        mavenCentral()
    }
}

include(":app", ":plugin:xray", ":plugin:mihomo")
rootProject.name = "MeowBox"

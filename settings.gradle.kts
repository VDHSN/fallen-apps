pluginManagement {
    includeBuild("build-logic")
    repositories {
        google()
        // Google's mirror of Maven Central first; Maven Central itself is the fallback.
        maven("https://maven-central.storage-download.googleapis.com/maven2/")
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositories {
        google()
        maven("https://maven-central.storage-download.googleapis.com/maven2/")
        mavenCentral()
    }
}
rootProject.name = "fallen-apps"
for (app in listOf("saff", "iris")) {
    for (module in listOf("app", "designsystem", "lint-rules", "konsist")) include(":apps:$app:$module")
}

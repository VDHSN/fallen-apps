plugins {
    id("fallen.android.library")
    id("fallen.android.compose")
    id("fallen.android.screenshot")
    id("fallen.android.ksp")
}

android {
    namespace = "app.iris.designsystem"
    defaultConfig { minSdk = 29 }
    testOptions {
        unitTests {
            // Robolectric downloads its Android jars from Google's Maven Central mirror, as the build does.
            all { it.systemProperty("robolectric.dependency.repo.url", "https://maven-central.storage-download.googleapis.com/maven2/") }
        }
    }
}

dependencies {
    implementation(libs.compose.ui)
    implementation(libs.compose.foundation)
    // The component catalog ships in every build; the app only offers it in debug builds.
    implementation(libs.showkase)
    ksp(libs.showkase.processor)
    // Showkase brings navigation-compose 2.7, which crashes on Compose UI 1.7 (LocalLifecycleOwner moved).
    implementation(libs.navigation.compose)
    // @Preview is compile-time only in release; debug gets it with ui-tooling.
    compileOnly(libs.compose.ui.tooling.preview)
    debugImplementation(libs.compose.ui.tooling)
    testImplementation(libs.composable.preview.scanner)
}

plugins {
    id("fallen.android.library")
    id("fallen.android.compose")
    id("fallen.android.screenshot")
    id("fallen.android.ksp")
}

android {
    namespace = "com.vdhsn.saff.designsystem"
    defaultConfig { minSdk = 26 }
}

dependencies {
    implementation(libs.compose.ui)
    implementation(libs.compose.material3)
    // The component catalog ships in every build, behind the app's dev mode.
    implementation(libs.showkase)
    implementation(libs.compose.material.icons.core)
    ksp(libs.showkase.processor)
    // @Preview is compile-time only in release; debug gets it with ui-tooling.
    compileOnly(libs.compose.ui.tooling.preview)
    debugImplementation(libs.compose.ui.tooling)
    testImplementation(libs.composable.preview.scanner)
}

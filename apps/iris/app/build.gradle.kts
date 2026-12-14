plugins {
    id("fallen.android.application")
    id("fallen.android.compose")
}

android {
    namespace = "app.iris"
    defaultConfig {
        applicationId = "com.vdhsn.iris"
        minSdk = 29
        targetSdk = 36
    }
    buildTypes {
        debug { manifestPlaceholders["appLabel"] = "Iris debug" }
        release { manifestPlaceholders["appLabel"] = "Iris" }
    }
    sourceSets["main"].assets.directories.add("../assets")
    androidResources { ignoreAssetsPattern = "params" }
}

dependencies {
    implementation(project(":apps:iris:designsystem"))
    lintChecks(project(":apps:iris:lint-rules"))
    implementation(libs.compose.foundation)
    implementation(libs.compose.ui)
    implementation(libs.activity.compose)
    implementation(libs.camera.camera2)
    implementation(libs.camera.lifecycle)
}

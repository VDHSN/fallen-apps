plugins {
    id("fallen.android.application")
    id("fallen.android.compose")
    id("fallen.android.screenshot")
    id("fallen.android.room")
}

android {
    namespace = "com.vdhsn.saff.launcher"

    defaultConfig {
        applicationId = "com.vdhsn.saff.launcher"
        minSdk = 26
        targetSdk = 37
        manifestPlaceholders["appLabel"] = "Saffron"
    }

    buildTypes {
        debug { manifestPlaceholders["appLabel"] = "Saffron debug" }
    }
}

dependencies {
    implementation(project(":apps:saff:designsystem"))
    lintChecks(project(":apps:saff:lint-rules"))
    implementation(libs.compose.ui)
    implementation(libs.compose.foundation)
    implementation(libs.activity.compose)
    implementation(libs.lifecycle.viewmodel.compose)
    implementation(libs.lifecycle.runtime.compose)
    implementation(libs.coroutines.android)
    implementation(libs.room.runtime)
    // src/main/baseline-prof.txt lists all of the launcher's own code to be compiled ahead of time at install,
    // so cold start and the first search don't run interpreted; Compose ships its own profile, merged with it.
    // This installs the profile on sideloaded installs, where Play doesn't.
    implementation(libs.profileinstaller)
    ksp(libs.room.compiler)
    implementation(libs.mlkit.genai.agent)
    implementation(libs.mlkit.genai.prompt)
    implementation(libs.mlkit.genai.decision)
    implementation(libs.appfunctions)
    ksp(libs.appfunctions.compiler)
}

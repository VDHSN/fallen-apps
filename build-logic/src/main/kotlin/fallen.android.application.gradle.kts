plugins {
    id("com.android.application")
    id("fallen.android.signing")
}

android {
    configureAndroid()
    buildFeatures.buildConfig = true
    buildTypes {
        debug { applicationIdSuffix = ".debug" }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
}

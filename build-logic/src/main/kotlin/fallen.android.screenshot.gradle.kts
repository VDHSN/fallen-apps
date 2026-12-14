// Roborazzi golden-image tests on Robolectric. Apply after fallen.android.application / fallen.android.library.
plugins { id("io.github.takahirom.roborazzi") }

dependencies {
    for (lib in listOf("junit", "robolectric", "roborazzi", "roborazzi-compose", "compose-ui-test-junit4")) {
        "testImplementation"(libs.findLibrary(lib).get())
    }
    "debugImplementation"(libs.findLibrary("compose-ui-test-manifest").get())
}

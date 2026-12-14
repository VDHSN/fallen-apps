plugins { id("fallen.jvm") }

dependencies {
    testImplementation(libs.konsist)
    testImplementation(libs.junit)
}

// Konsist resolves the paths in the tests against the repository root and reads this app's other modules.
tasks.test {
    val appDir = projectDir.parentFile
    inputs.files(fileTree("$appDir/designsystem/src/main"), fileTree("$appDir/app/src/main"))
}

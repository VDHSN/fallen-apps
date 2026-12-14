plugins { id("fallen.jvm") }

dependencies {
    compileOnly(libs.lint.api)
    compileOnly(libs.lint.checks)
}

tasks.jar {
    manifest { attributes("Lint-Registry-v2" to "com.vdhsn.saff.lint.SaffronIssueRegistry") }
}

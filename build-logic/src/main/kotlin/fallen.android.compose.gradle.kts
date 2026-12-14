// Apply after fallen.android.application / fallen.android.library.
import com.android.build.api.dsl.CommonExtension

plugins { id("org.jetbrains.kotlin.plugin.compose") }

extensions.configure<CommonExtension> { buildFeatures.compose = true }

dependencies {
    "implementation"(platform(libs.findLibrary("compose-bom").get()))
}

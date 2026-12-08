import com.skydoves.compose.stability.gradle.StabilityCheckTask

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlinX.compose)
    alias(libs.plugins.stability.analyzer)
    id("manga.android")
    id("manga.spotless")
    id("manga.detekt")
    id("manga.coverage")
}

android {
    namespace = "com.spiderbiggen.manga.design"

    buildFeatures { compose = true }

    testOptions { unitTests { isIncludeAndroidResources = true } }
}

kotlin {
    compilerOptions {
        freeCompilerArgs.add("-Xreturn-value-checker=full")
    }
}

tasks.withType<StabilityCheckTask>().configureEach {
    dependsOn("compileDebugUnitTestKotlin")
}

dependencies {
    implementation(libs.kotlin.stdlib)
    implementation(libs.kotlinX.collections.immutable)

    // Compose
    implementation(platform(libs.androidX.compose.bom))
    implementation(libs.androidX.compose.ui)
    implementation(libs.androidX.compose.uiGraphics)
    implementation(libs.androidX.compose.material3)
    implementation(libs.androidX.compose.animation)
    implementation(libs.androidX.compose.foundation)
    implementation(libs.androidX.compose.uiToolingPreview)
    debugImplementation(libs.androidX.compose.uiTooling)

    // Testing
    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    testImplementation(platform(libs.androidX.compose.bom))
    testImplementation(libs.androidX.compose.uiTestJunit4)
    debugImplementation(libs.androidX.compose.uiTestManifest)

    detektRuleSet(libs.compose.rules.detekt)
}

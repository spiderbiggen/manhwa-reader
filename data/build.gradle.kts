plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlinX.serialization)
    alias(libs.plugins.google.ksp)
    alias(libs.plugins.room3)
    id("manga.android")
    id("manga.spotless")
    id("manga.detekt")
    id("manga.coverage")
}

android {
    namespace = "com.spiderbiggen.manga.data"

    defaultConfig {
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    testOptions { unitTests.isReturnDefaultValues = true }
    buildFeatures {
        buildConfig = true
    }
}

kotlin {
    compilerOptions {
        freeCompilerArgs.add("-XXLanguage:+PropertyParamAnnotationDefaultTargetMode")
        freeCompilerArgs.add("-Xreturn-value-checker=full")
        freeCompilerArgs.add("-XXLanguage:+UnnamedLocalVariables")
    }
}

room3 {
    schemaDirectory("$projectDir/schemas")
}

dependencies {
    implementation(project(":domain"))

    implementation(libs.androidX.core.ktx)
    implementation(libs.androidX.appcompat)

    // Firebase
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.analytics)

    // Koin
    implementation(platform(libs.koin.bom))
    implementation(libs.koin.android)
    implementation(libs.koin.androidx.workmanager)

    // Kotlin
    implementation(libs.kotlin.stdlib)
    implementation(libs.kotlinX.serialization)
    implementation(libs.kotlinX.datetime)
    implementation(libs.kotlinX.coroutines.android)
    implementation(libs.kotlinX.collections.immutable)

    // room3
    implementation(libs.androidX.room3.runtime)
    ksp(libs.androidX.room3.compiler)

    // WorkManager
    implementation(libs.androidX.work.runtime)

    // Datastore
    implementation(libs.androidX.datastore.preferences)

    // Ktor
    implementation(platform(libs.ktor.bom))
    implementation(libs.ktor.client.core)
    implementation(libs.ktor.client.okhttp)
    implementation(libs.ktor.client.logging)
    implementation(libs.ktor.client.content.negotiation)
    implementation(libs.ktor.serialization.kotlinx.json)
    implementation(libs.ktor.client.auth)
    implementation(libs.ktor.client.encoding)

    // Coil
    implementation(platform(libs.coil.bom))
    implementation(libs.coil)

    // Arrow
    implementation(platform(libs.arrow.bom))
    implementation(libs.arrow.core)
    implementation(libs.arrow.fx.coroutines)

    // Testing
    testImplementation(libs.junit)
    testImplementation(libs.ktor.client.mock)
    testImplementation(libs.androidX.room3.test)
    androidTestImplementation(libs.androidX.test.core)
    androidTestImplementation(libs.androidX.test.ext.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.kotlinX.coroutines.test)
    androidTestImplementation(libs.androidX.room3.test)
}

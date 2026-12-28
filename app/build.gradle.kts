import com.skydoves.compose.stability.gradle.StabilityCheckTask
import java.util.Properties
import org.gradle.kotlin.dsl.withType

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlinX.compose)
    alias(libs.plugins.google.ksp)
    alias(libs.plugins.google.gms.google.services)
    alias(libs.plugins.google.crashlytics)
    alias(libs.plugins.stability.analyzer)
    id("manga.android")
    id("manga.spotless")
    id("manga.detekt")
    id("manga.coverage")
}

android {
    namespace = "com.spiderbiggen.manga"

    buildFeatures {
        compose = true
        buildConfig = true
    }

    defaultConfig {
        applicationId = "com.spiderbiggen.manga"
        targetSdk = 37
        versionCode = 100
        versionName = "1.38.1"
    }

    signingConfigs {
        create("release") {
            val properties =
                Properties().apply {
                    try {
                        load(rootProject.rootDir.resolve("local.properties").reader())
                    } catch (e: Exception) {
                        System.err.println("Failed to load local.properties: ${e.message}")
                    }
                }
            properties.getProperty("signing.keystore")?.let {
                storeFile = rootProject.rootDir.resolve(it)
                storePassword = properties.getProperty("signing.password")
                keyAlias = properties.getProperty("signing.alias")
                keyPassword = properties.getProperty("signing.password")
            }
        }
    }

    buildTypes {
        release {
            signingConfig = signingConfigs.getByName("release")
            optimization {
                enable = true
            }
        }
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
        }
    }

    testOptions {
        unitTests {
            // Robolectric tests need the merged resources for the notification texts.
            isIncludeAndroidResources = true
        }
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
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
    implementation(project(":data"))
    implementation(project(":domain"))
    implementation(project(":presentation"))

    implementation(libs.androidX.core.ktx)
    implementation(libs.androidX.core.splashscreen)
    implementation(libs.android.material)

    // Firebase
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.analytics)
    implementation(libs.firebase.crashlytics)
    implementation(libs.firebase.installations)
    implementation(libs.firebase.messaging)

    // Koin
    implementation(platform(libs.koin.bom))
    implementation(libs.koin.android)
    implementation(libs.koin.androidx.workmanager)
    implementation(libs.koin.androidx.compose)
    implementation(libs.koin.navigation3)

    // WorkManager
    implementation(libs.androidX.work.runtime)

    // Coroutines
    implementation(libs.kotlinX.coroutines.android)
    implementation(libs.kotlinX.coroutines.playServices)

    // Viewmodel
    implementation(libs.androidX.lifecycle.viewmodel.compose)

    // Compose
    implementation(platform(libs.androidX.compose.bom))
    implementation(libs.androidX.compose.activity)
    implementation(libs.androidX.compose.ui)
    implementation(libs.androidX.compose.uiGraphics)
    implementation(libs.androidX.compose.uiToolingPreview)
    implementation(libs.androidX.compose.material3)
    debugImplementation(libs.androidX.compose.uiTooling)
    debugImplementation(libs.androidX.compose.uiTestManifest)

    // Coil
    implementation(platform(libs.coil.bom))
    implementation(libs.coil)

    // Testing
    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidX.test.ext.junit)
    testImplementation(libs.koin.test)
    testImplementation(platform(libs.ktor.bom))
    testImplementation(libs.ktor.client.core)
    androidTestImplementation(libs.androidX.test.ext.junit)
    androidTestImplementation(libs.espresso.core)
    // this is required for linting even though the IDE says it is duplicated
    androidTestImplementation(platform(libs.androidX.compose.bom))
    androidTestImplementation(libs.androidX.compose.uiTestJunit4)

    detektRuleSet(libs.compose.rules.detekt)
}

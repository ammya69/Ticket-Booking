// Top-level build file where you can add configuration options common to all sub-projects/modules.

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.google.gms.google.services) apply false
    id("com.google.dagger.hilt.android") version "2.48" apply false
}

// Make sure your Kotlin version is set to 1.9.10 in your version catalog (gradle/libs.versions.toml):
//
// [versions]
// kotlin = "1.9.10"
//
// [plugins]
// kotlin-android = { id = "org.jetbrains.kotlin.android", version.ref = "kotlin" }
//
// Or, if you do not use version catalogs, set in your project-level build.gradle.kts:
//
// plugins {
//     kotlin("android") version "1.9.10" apply false
//     // ...other plugins...
// }


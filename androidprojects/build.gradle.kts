import com.android.build.gradle.AppExtension
import com.android.build.gradle.AppPlugin
import com.android.build.gradle.LibraryExtension
import com.android.build.gradle.LibraryPlugin

// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.google.dagger.hilt.android) apply false
    alias(libs.plugins.jetbrains.kotlin.plugin.serialization) apply false
}
subprojects {
    project.plugins.configure(project = project)
}

buildscript {
    dependencies {
        classpath(libs.mapsplatform.secrets.gradle.plugin)
    }
}

fun PluginContainer.configure(project: Project) {
    whenPluginAdded {
        when (this) {
            is AppPlugin -> project.extensions
                .getByType<AppExtension>()
                .apply { applyCommons() }

            is LibraryPlugin -> project.extensions
                .getByType<LibraryExtension>()
                .apply { applyCommons() }
        }
    }
}

fun AppExtension.applyCommons() {
    compileSdkVersion(libs.versions.compileSdk.get())

    compileOptions.apply {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

fun LibraryExtension.applyCommons() {
    compileSdk = libs.versions.compileSdk.get().toInt()

    defaultConfig.apply {
        minSdk = libs.versions.minSdk.get().toInt()

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles("consumer-rules.pro")
    }

    compileOptions.apply {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildTypes {
        getByName("release") {
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
}

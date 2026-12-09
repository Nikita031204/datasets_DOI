import java.util.Properties
import org.jetbrains.kotlin.gradle.tasks.KotlinCompilationTask
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidMultiplatformLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.kotlinSerialization)
}

kotlin {
    jvm {
        compilerOptions { moduleName.set("datacite_shared") }
    }
    
    js {
        browser()
        binaries.executable()
    }
    
    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser()
        binaries.executable()
    }
    
    android {
       namespace = "org.cross.cite.shared"
       compileSdk = libs.versions.android.compileSdk.get().toInt()
       minSdk = libs.versions.android.minSdk.get().toInt()
    
       compilerOptions {
           jvmTarget = JvmTarget.JVM_11
       }
       androidResources {
           enable = true
       }
       withHostTest {
           isIncludeAndroidResources = true
       }
       withDeviceTestBuilder {
           sourceSetTreeName = "test"
       }.configure {
           instrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
       }
    }
    
    sourceSets {
        jvmMain.dependencies {
            implementation(libs.ktor.client.java)
        }
        wasmJsMain.dependencies {
            implementation(libs.ktor.client.js)
        }
        androidMain.dependencies {
            implementation(libs.ktor.client.okhttp)
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.compose.uiTooling)
        }
        commonMain.dependencies {
            implementation(libs.ktor.client.core)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.kotlinx.collections.immutable)
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.androidx.lifecycle.viewmodelCompose)
            implementation(libs.androidx.lifecycle.runtimeCompose)
            implementation(libs.navigation3.runtime)
            implementation(libs.navigation3.ui)
            implementation(libs.kotlinx.coroutinesCore)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
        jsMain.dependencies {
            implementation(libs.wrappers.browser)
            implementation(libs.ktor.client.js)
        }
    }
}

dependencies {
    androidRuntimeClasspath(libs.compose.uiTooling)
}

composeCompiler {
    reportsDestination = layout.buildDirectory.dir("compose_compiler/reports")
    metricsDestination = layout.buildDirectory.dir("compose_compiler/metrics")
    stabilityConfigurationFiles.add(rootProject.layout.projectDirectory.file("compose-stability.conf"))
}

compose.resources {
    publicResClass = true
    packageOfResClass = "org.cross.cite.resources"
}

val localSettings = Properties().apply {
    rootProject.file("local.properties").takeIf { it.exists() }?.inputStream()?.use { load(it) }
}
val apiBaseUrl = providers.gradleProperty("datacite.baseUrl")
    .orElse(localSettings.getProperty("datacite.baseUrl", ""))
val generatedNetworkDirectory = layout.buildDirectory.dir("generated/network/commonMain")
val generateNetworkConfig by tasks.registering {
    val configuredBaseUrl = apiBaseUrl
    val outputDirectory = generatedNetworkDirectory
    inputs.property("apiBaseUrl", apiBaseUrl)
    outputs.dir(generatedNetworkDirectory)
    doLast {
        val value = configuredBaseUrl.get().trim().trimEnd('/')
        require(value.startsWith("https://") || value.startsWith("http://")) {
            "Set datacite.baseUrl in local.properties or pass -Pdatacite.baseUrl=<server>"
        }
        val escaped = value.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "").replace("\r", "")
        val output = outputDirectory.get().file("org/cross/cite/data/network/NetworkConfig.kt").asFile
        output.parentFile.mkdirs()
        output.writeText("package org.cross.cite.data.network\n\ninternal const val API_BASE_URL = \"$escaped\"\n")
    }
}
kotlin.sourceSets.commonMain { kotlin.srcDir(generatedNetworkDirectory) }
tasks.withType<KotlinCompilationTask<*>>().configureEach { dependsOn(generateNetworkConfig) }

import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl

plugins {
    // Versions pinned to exactly match Tisket (and CMP-10038's affected set): the umbrella Compose
    // Multiplatform artifacts at 1.11.1, with material3 separately at 1.11.0-alpha07 below.
    kotlin("multiplatform") version "2.4.0"
    id("org.jetbrains.compose") version "1.11.1"
    id("org.jetbrains.kotlin.plugin.compose") version "2.4.0"
}

kotlin {
    jvm()

    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser()
        binaries.executable()
    }

    sourceSets {
        commonMain.dependencies {
            // Explicit coordinates (not the `compose.*` DSL accessors) so material3 stays pinned to
            // 1.11.0-alpha07 while the rest of Compose is 1.11.1 — the exact mix Tisket ships and the
            // version where desktop is fixed (UTC-pinned) but web is not.
            implementation("org.jetbrains.compose.runtime:runtime:1.11.1")
            implementation("org.jetbrains.compose.foundation:foundation:1.11.1")
            implementation("org.jetbrains.compose.ui:ui:1.11.1")
            implementation("org.jetbrains.compose.material3:material3:1.11.0-alpha07")
            implementation("org.jetbrains.kotlinx:kotlinx-datetime:0.7.0")
        }
        jvmMain.dependencies {
            implementation(compose.desktop.currentOs)
        }
        wasmJsMain.dependencies {
            implementation("org.jetbrains.kotlinx:kotlinx-browser:0.3")
        }
    }
}

compose.desktop {
    application {
        mainClass = "demo.MainKt"
        nativeDistributions {
            targetFormats(TargetFormat.Msi, TargetFormat.Deb)
            packageName = "DatePickerTzDemo"
            packageVersion = "1.0.0"
        }
    }
}

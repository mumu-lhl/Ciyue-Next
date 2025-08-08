import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.composeHotReload)
    alias(libs.plugins.sqldelight)
}

kotlin {
    androidTarget {
        @OptIn(ExperimentalKotlinGradlePluginApi::class)
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_21)
        }
    }

    listOf(
        iosX64(),
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "ComposeApp"
            isStatic = true
        }
    }

    jvm("desktop")

    sourceSets {
        val commonJvmAndroid = create("commonJvmAndroid") {
            dependsOn(commonMain.get())
            dependencies {
                implementation(libs.bcprov.jdk15on)
                implementation(libs.commons.text)
                implementation(libs.kotlinx.coroutines.core)
            }
        }

        val androidMain by getting {
            dependsOn(commonJvmAndroid)
            dependencies {
                implementation(compose.preview)
                implementation(libs.androidx.activity.compose)
                implementation(libs.kotlinx.coroutines.android)
                implementation(libs.sqldelight.android)
            }
        }

        commonMain.dependencies {
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.material3)
            implementation(compose.ui)
            implementation(compose.components.resources)
            implementation(compose.components.uiToolingPreview)
            implementation(libs.androidx.lifecycle.viewmodelCompose)
            implementation(libs.androidx.lifecycle.runtimeCompose)
            implementation(libs.androidx.navigation.compose)
            implementation(libs.compose.material.icons.extended)
            implementation(libs.koin.core)
            implementation(libs.koin.compose)
            implementation(libs.koin.viewmodel)
            implementation(libs.koin.viewmodel.navigation)
            implementation(libs.androidx.datastore)
            implementation(libs.androidx.datastore.preferences)
            implementation("io.github.shadmanadman:kwebview:1.31.0")
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }

        val desktopMain by getting {
            dependsOn(commonJvmAndroid)
            dependencies {
                implementation(compose.desktop.currentOs)
                implementation(libs.kotlinx.coroutinesSwing)
                implementation(libs.sqldelight.jvm)

                val os = System.getProperty("os.name").lowercase()
                val arch = System.getProperty("os.arch").lowercase()

                val classifier = when {
                    "windows" in os -> "win"
                    "mac" in os -> {
                        if (arch == "aarch64") "mac-aarch64" else "mac"
                    }

                    "linux" in os -> "linux"
                    else -> error("Unsupported OS for JavaFX: $os")
                }

                val javafxVersion = "21.0.2"

                implementation("org.openjfx:javafx-base:$javafxVersion:$classifier")
                implementation("org.openjfx:javafx-graphics:$javafxVersion:$classifier")
                implementation("org.openjfx:javafx-controls:$javafxVersion:$classifier")
                implementation("org.openjfx:javafx-web:$javafxVersion:$classifier")
                implementation("org.openjfx:javafx-swing:$javafxVersion:$classifier")
                implementation("org.openjfx:javafx-media:$javafxVersion:$classifier")
            }
        }
    }
}

android {
    namespace = "org.eu.mumulhl.ciyue.next"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "org.eu.mumulhl.ciyue.next"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = 1
        versionName = "1.0"
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
}

dependencies {
    debugImplementation(compose.uiTooling)
}

compose.desktop {
    application {
        mainClass = "org.eu.mumulhl.ciyue.next.MainKt"

        jvmArgs += listOf(
//            "--add-modules", "javafx.controls,javafx.swing,javafx.web"
//            "--add-modules", "javafx.web"
        )

        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "org.eu.mumulhl.ciyue.next"
            packageVersion = "1.0.0"
        }
    }
}

sqldelight {
    databases {
        create("Database") {
            packageName.set("org.eu.mumulhl.ciyue.next")
        }
    }
}
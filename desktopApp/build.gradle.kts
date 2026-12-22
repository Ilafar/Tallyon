import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

dependencies {
    implementation(project(":shared"))

    implementation(compose.desktop.currentOs)
    implementation(libs.kotlinx.coroutinesSwing)

    implementation(libs.compose.uiToolingPreview)
}

compose.desktop {
    application {
        mainClass = "com.tallyon.app.MainKt"

        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Exe, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "Tallyon"
            packageVersion = "1.0.0"
            includeAllModules = true

            windows {
                menuGroup = "Tallyon"
                shortcut = true
                dirChooser = true
                perUserInstall = true
                upgradeUuid = "c7d4e8a2-5b91-4f3c-9a12-8e6f1a2b3c4d"
                iconFile.set(project.file("src/main/resources/icons/app_icon.ico"))
            }
            macOS {
                bundleID = "com.tallyon.app"
                iconFile.set(project.file("src/main/resources/icons/app_icon.icns"))
            }
            linux {
                iconFile.set(project.file("src/main/resources/icons/app_icon.png"))
            }
        }
    }
}
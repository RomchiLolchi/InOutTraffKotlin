import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.composeHotReload)
    kotlin("plugin.dataframe") version "2.2.20"
}

kotlin {
    jvm()
    
    sourceSets {
        commonMain.dependencies {
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.material3)
            implementation(compose.ui)
            implementation(compose.components.resources)
            implementation(compose.components.uiToolingPreview)
            implementation(libs.androidx.lifecycle.viewmodelCompose)
            implementation(libs.androidx.lifecycle.runtimeCompose)
            implementation(libs.components.res)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
        jvmMain.dependencies {
            implementation(compose.desktop.currentOs)
            implementation(libs.kotlinx.coroutinesCore)
            implementation(libs.kotlinx.coroutinesSwing)
            implementation(libs.kotlin.navigation)
            
            implementation(libs.koin.core)
            implementation(libs.koin.compose)
            implementation(libs.koin.compose.viewmodel)
            implementation(libs.koin.compose.viewmodel.navigation)
            
            implementation(libs.jdbc.dataframe)
            implementation(libs.jdbc.pgsql)
            
            implementation(libs.compose.table)
            implementation(libs.components.res)
            
            implementation(libs.plot.kernel)
            implementation(libs.plot.multi)
            implementation(libs.plot.compose)
        }
    }
}

compose.desktop {
    application {
        mainClass = "ru.romchilolchi.inouttraffkotlin.MainKt"
        
        nativeDistributions {
            macOS {
                iconFile.set(file("${project.rootDir}/icons/macosicon.icns"))
            }
            windows {
                iconFile.set(file("${project.rootDir}/icons/winicon.ico"))
            }
            linux {
                iconFile.set(file("${project.rootDir}/icons/linuxicon.png"))
            }
            
            licenseFile = file("${project.rootDir}/LICENSE.txt")
            description = "Traffic database inspector"
            targetFormats(TargetFormat.Dmg, TargetFormat.Exe, TargetFormat.Deb)
            packageName = "InOutTraff Kotlin"
            packageVersion = "1.0.0"
        }
    }
}

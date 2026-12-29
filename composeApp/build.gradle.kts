import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.io.FilterReader
import java.io.Reader
import java.io.StringReader

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.composeHotReload)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.googleServices)
    alias(libs.plugins.firebaseCrashlytics)
}

kotlin {
    androidTarget {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_11)
        }
    }
    
    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "ComposeApp"
            isStatic = true
        }
    }
    
    jvm()
    
    js {
        browser()
        binaries.executable()
    }
    
    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser()
        binaries.executable()
    }
    
    sourceSets {
        androidMain.dependencies {
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.androidx.activity.compose)
            implementation(libs.androidx.fragment)
        }
        commonMain.dependencies {
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.uiToolingPreview)
            implementation(compose.materialIconsExtended)
            implementation(libs.androidx.lifecycle.viewmodelCompose)
            implementation(libs.androidx.lifecycle.runtimeCompose)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.kotlinx.datetime)
            implementation(libs.ktor.client.core)
            implementation(libs.ktor.client.content.negotiation)
            implementation(libs.ktor.client.mock)
            implementation(libs.ktor.serialization.kotlinx.json)
            implementation(libs.navigation.compose)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
        jvmMain.dependencies {
            implementation(compose.desktop.currentOs)
            implementation(libs.kotlinx.coroutinesSwing)
            implementation(libs.ktor.client.okhttp)
        }
        androidMain.dependencies {
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.androidx.activity.compose)
            implementation(libs.androidx.fragment)
            implementation(libs.ktor.client.android)
            
            // Firebase (Android)
            implementation(project.dependencies.platform(libs.firebase.bom))
            implementation(libs.firebase.analytics)
            implementation(libs.firebase.crashlytics)
        }
        iosMain.dependencies {
            implementation(libs.ktor.client.darwin)
        }
        jsMain.dependencies {
            implementation(libs.ktor.client.js)
        }
        wasmJsMain.dependencies {
            implementation(libs.ktor.client.js)
        }
    }
}

class LegalTextReader(source: Reader) : FilterReader(
    StringReader(
        source.use { it.readText() }
            .substringAfter("<body>")
            .substringBefore("</body>")
            .replace(Regex("<[^>]+>"), "")
            .trimIndent()
            .lines()
            .joinToString("\n\n", postfix = "\n")
    )
)

val syncCommonComposeResources = tasks.register<Sync>("syncCommonComposeResources") {
    from("src/commonMain/composeResources")
    from(rootProject.files("LICENSE", "COPYRIGHT.txt", "THIRD_PARTY_LICENSES.md", "Apache-2.0.txt")) {
        into("files")
        rename("^LICENSE$", "LICENSE.txt")
    }
    from(rootProject.file("licenses")) { into("files/licenses") }
    from("src/webMain/resources") {
        include("terms.html", "privacy.html")
        into("files")
        rename("(.+)[.]html", "$1.txt")
        filteringCharset = "UTF-8"
        filter(LegalTextReader::class.java)
    }
    into(layout.buildDirectory.dir("generated/commonComposeResources"))
}

compose.resources {
    customDirectory("commonMain", layout.dir(syncCommonComposeResources.map { it.destinationDir }))
}

android {
    namespace = "com.vasmarfas.smsnode"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "com.vasmarfas.smsnode"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = System.getenv("APP_VERSION_CODE")?.toIntOrNull() ?: 6
        versionName = System.getenv("APP_VERSION_NAME") ?: "1.1.0"
    }
    signingConfigs {
        create("release") {
            storeFile = System.getenv("KEYSTORE_PATH")?.let { file(it) }
            storePassword = System.getenv("KEYSTORE_PASSWORD")
            keyAlias = System.getenv("KEY_ALIAS")
            keyPassword = System.getenv("KEY_PASSWORD")
        }
    }
    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("release")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    debugImplementation(libs.compose.uiTooling)
}

tasks.matching { it.name == "createDistributable" }.configureEach {
    val app = layout.buildDirectory.dir("compose/binaries/main/app")
    doLast {
        val runtime = app.get().asFile.resolve(when {
            System.getProperty("os.name").startsWith("Mac") -> "SMSNode.app/Contents/runtime/Contents/Home"
            System.getProperty("os.name").startsWith("Windows") -> "SMSNode/runtime"
            else -> "SMSNode/lib/runtime"
        })
        check(runtime.resolve("legal/java.base/LICENSE").isFile) { "Missing Java license in $runtime" }
    }
}

compose.desktop {
    application {
        javaHome = System.getenv("JAVA_HOME") ?: System.getProperty("java.home")
        mainClass = "com.vasmarfas.smsnode.MainKt"

        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Pkg, TargetFormat.Msi, TargetFormat.Exe, TargetFormat.Deb, TargetFormat.Rpm)
            packageName = "SMSNode"
            licenseFile.set(rootProject.file("LICENSE"))
            packageVersion = System.getenv("APP_VERSION_NAME") ?: "1.0.0"

            macOS {
                iconFile.set(project.file("icons/logo.png"))
                bundleID = "com.vasmarfas.smsnode"
                
                infoPlist {
                    extraKeysRawXml = """
                        <key>LSMinimumSystemVersion</key>
                        <string>12.0</string>
                    """.trimIndent()
                }
                
                val isAppStoreRelease = project.hasProperty("macOsAppStoreRelease")
                appStore = isAppStoreRelease
                
                val buildVersion = System.getenv("APP_VERSION_CODE")
                if (buildVersion != null && buildVersion.isNotBlank()) {
                    packageBuildVersion = buildVersion
                }
                
                val identity = System.getenv("APPLE_DEVELOPER_ID_IDENTITY")
                if (!identity.isNullOrBlank()) {
                    signing {
                        sign.set(true)
                        this.identity.set(identity)
                    }
                }
                
                if (isAppStoreRelease) {
                    appStore = true
                    // Файлы для Mac App Store (вам нужно будет их создать и положить в корень composeApp)
                    val provFile = project.file("embedded.provisionprofile")
                    if (provFile.exists()) provisioningProfile.set(provFile)
                    
                    val runtimeProvFile = project.file("runtime.provisionprofile")
                    if (runtimeProvFile.exists()) runtimeProvisioningProfile.set(runtimeProvFile)
                    
                    val entFile = project.file("entitlements.plist")
                    if (entFile.exists()) entitlementsFile.set(entFile)
                    
                    val runtimeEntFile = project.file("runtime-entitlements.plist")
                    if (runtimeEntFile.exists()) runtimeEntitlementsFile.set(runtimeEntFile)
                }

                val appleId = System.getenv("APPLE_ID")
                if (!appleId.isNullOrBlank()) {
                    notarization {
                        appleID.set(appleId)
                        password.set(System.getenv("APPLE_ID_PASSWORD"))
                        teamID.set(System.getenv("APPLE_TEAM_ID"))
                    }
                }
            }
            windows {
                iconFile.set(project.file("icons/logo.ico"))
            }
            linux {
                iconFile.set(project.file("icons/logo.png"))
            }
        }
    }
}

tasks.withType<org.jetbrains.compose.desktop.application.tasks.AbstractJPackageTask>().configureEach {
    freeArgs.add("--verbose")
}


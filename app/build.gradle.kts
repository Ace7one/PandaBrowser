import java.util.Properties
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.nio.charset.StandardCharsets

val versionPropsFile = rootProject.file("version.properties")
val versionProps = Properties()

if (versionPropsFile.exists()) {
    val cleanContent = versionPropsFile.readText(StandardCharsets.UTF_8).replace("\u0000", "")
    versionProps.load(cleanContent.reader())
} else {
    versionProps["VERSION_MAJOR"] = "3"
    versionProps["VERSION_MINOR"] = "2"
    versionProps["VERSION_PATCH"] = "0"
    versionProps["VERSION_CODE"] = "45"
    OutputStreamWriter(FileOutputStream(versionPropsFile), StandardCharsets.UTF_8).use {
        versionProps.store(it, null)
    }
}

val vMajor = versionProps.getProperty("VERSION_MAJOR")?.toInt() ?: 3
val vMinor = versionProps.getProperty("VERSION_MINOR")?.toInt() ?: 2
val vPatch = versionProps.getProperty("VERSION_PATCH")?.toInt() ?: 0
val vCode = versionProps.getProperty("VERSION_CODE")?.toInt() ?: 45
val vName = "$vMajor.$vMinor.$vPatch (Alpha)"

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.panda.browser"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.panda.browser"
        minSdk = 31
        targetSdk = 37
        versionCode = vCode
        versionName = vName

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            signingConfig = signingConfigs.getByName("debug")
            isMinifyEnabled = true
            isShrinkResources = false
            isDebuggable = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    testOptions {
        unitTests.isReturnDefaultValues = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    testImplementation(libs.junit)
    testImplementation("org.json:json:20240303")
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.swiperefreshlayout:swiperefreshlayout:1.1.0")
    implementation("androidx.webkit:webkit:1.14.0")
    implementation("io.coil-kt:coil-compose:2.7.0")
}

val versionFile = layout.projectDirectory.file("../version.properties")
val autoIncrementVersion = tasks.register("autoIncrementVersion") {
    val propFile = versionFile.asFile
    inputs.file(propFile)
    outputs.file(propFile)
    doLast {
        if (propFile.exists()) {
            val props = Properties()
            val cleanContent = propFile.readText(StandardCharsets.UTF_8).replace("\u0000", "")
            props.load(cleanContent.reader())
            
            val currentPatch = props.getProperty("VERSION_PATCH")?.toInt() ?: 0
            val currentCode = props.getProperty("VERSION_CODE")?.toInt() ?: 45
            
            props.setProperty("VERSION_PATCH", (currentPatch + 1).toString())
            props.setProperty("VERSION_CODE", (currentCode + 1).toString())
            
            OutputStreamWriter(FileOutputStream(propFile), StandardCharsets.UTF_8).use {
                props.store(it, "Auto-incremented by Gradle build")
            }
            println("Auto-incremented version to ${props.getProperty("VERSION_MAJOR")}.${props.getProperty("VERSION_MINOR")}.${props.getProperty("VERSION_PATCH")} (Alpha) with versionCode ${props.getProperty("VERSION_CODE")}")
        }
    }
}

tasks.matching { it.name == "assembleRelease" || it.name == "assembleDebug" }.configureEach {
    finalizedBy(autoIncrementVersion)
}
import java.util.Properties
import java.io.FileInputStream
import java.io.FileOutputStream

val versionPropsFile = rootProject.file("version.properties")
val versionProps = Properties()

if (versionPropsFile.exists()) {
    versionProps.load(FileInputStream(versionPropsFile))
} else {
    versionProps["VERSION_MAJOR"] = "3"
    versionProps["VERSION_MINOR"] = "1"
    versionProps["VERSION_PATCH"] = "3"
    versionProps["VERSION_CODE"] = "42"
    versionProps.store(FileOutputStream(versionPropsFile), null)
}

val vMajor = versionProps.getProperty("VERSION_MAJOR")?.toInt() ?: 3
val vMinor = versionProps.getProperty("VERSION_MINOR")?.toInt() ?: 1
val vPatch = versionProps.getProperty("VERSION_PATCH")?.toInt() ?: 3
val vCode = versionProps.getProperty("VERSION_CODE")?.toInt() ?: 42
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

val autoIncrementVersion = tasks.register("autoIncrementVersion") {
    doLast {
        val f = File("../version.properties")
        if (f.exists()) {
            val props = Properties()
            props.load(FileInputStream(f))
            
            val currentPatch = props.getProperty("VERSION_PATCH")?.toInt() ?: 3
            val currentCode = props.getProperty("VERSION_CODE")?.toInt() ?: 42
            
            props.setProperty("VERSION_PATCH", (currentPatch + 1).toString())
            props.setProperty("VERSION_CODE", (currentCode + 1).toString())
            
            props.store(FileOutputStream(f), "Auto-incremented by Gradle build")
            println("Auto-incremented version to ${props.getProperty("VERSION_MAJOR")}.${props.getProperty("VERSION_MINOR")}.${props.getProperty("VERSION_PATCH")} (Alpha) with versionCode ${props.getProperty("VERSION_CODE")}")
        }
    }
}

tasks.whenTaskAdded {
    if (name == "assembleRelease" || name == "assembleDebug") {
        finalizedBy(autoIncrementVersion)
    }
}
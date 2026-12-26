plugins {
    id("com.android.application")
}

// ============================================================
// APP SETTINGS - edit this block when starting a new app
// ============================================================
val appName = "My App"                       // name shown under the icon
val appId = "com.hotwheelz3000.app"          // must be unique per app
val startUrl = "https://example.com"         // site the app opens
val appVersion = "1.0"                       // bump for a new version
// ============================================================

// Build number comes from GitHub Actions (run number); 1 for local builds
val buildNumber = (System.getenv("BUILD_NUMBER") ?: "1").toInt()

// In-app update check reads update.json from this repo's latest release.
// Filled in automatically on GitHub Actions; empty (off) for local builds.
val repo = System.getenv("GITHUB_REPOSITORY") ?: ""
val updateUrl = if (repo.isNotEmpty())
    "https://github.com/$repo/releases/latest/download/update.json" else ""

// Rust core (../rust). The workflow builds it into app/build/rust (the .so and
// its Kotlin bindings) before Gradle runs. Without rust/ (or when the app does not use it)
// the app uses src/norust, where RustCore.version() returns null.
val rustOut = layout.buildDirectory.dir("rust").get().asFile
val hasRust = rootProject.file("rust/Cargo.toml").exists() &&
    rustOut.resolve("kotlin").exists()

android {
    namespace = "com.hotwheelz3000.app"
    compileSdk = 37

    defaultConfig {
        applicationId = appId
        minSdk = 26
        targetSdk = 37
        versionCode = buildNumber
        versionName = appVersion

        resValue("string", "app_name", appName)
        buildConfigField("String", "START_URL", "\"$startUrl\"")
        buildConfigField("String", "UPDATE_URL", "\"$updateUrl\"")
    }

    // Same key every build, so new APKs install over old ones.
    // For sideloading only - not for the Play Store.
    signingConfigs {
        create("sideload") {
            storeFile = rootProject.file("keystore/sideload.jks")
            storePassword = "sideload"
            keyAlias = "sideload"
            keyPassword = "sideload"
        }
    }

    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("sideload")
        }
        getByName("debug") {
            signingConfig = signingConfigs.getByName("sideload")
        }
    }

    buildFeatures {
        buildConfig = true
        resValues = true
    }

    sourceSets {
        getByName("main") {
            if (hasRust) {
                kotlin.srcDir(rustOut.resolve("kotlin"))
                kotlin.srcDir("src/rust/java")
                jniLibs.srcDir(rustOut.resolve("jniLibs"))
            } else {
                kotlin.srcDir("src/norust/java")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    lint {
        abortOnError = false
        checkReleaseBuilds = false
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.20.0")
    implementation("androidx.activity:activity-ktx:1.13.0")
    implementation("androidx.webkit:webkit:1.18.0")
    implementation("androidx.swiperefreshlayout:swiperefreshlayout:1.2.0")
    // The Rust core's Kotlin bindings call the .so through JNA.
    if (hasRust) implementation("net.java.dev.jna:jna:5.17.0@aar")
}

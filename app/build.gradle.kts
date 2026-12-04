import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
}

// Release signing comes from keystore.properties (not in git). Without it, release falls back to debug signing.
val signing = Properties().apply {
    rootProject.file("keystore.properties").takeIf { it.exists() }?.inputStream()?.use { load(it) }
}

android {
    namespace = "app.svitlograf"
    compileSdk = 37

    defaultConfig {
        applicationId = "app.svitlograf"
        minSdk = 26
        targetSdk = 37
        versionCode = 7
        versionName = "1.2.1"
    }

    buildFeatures { buildConfig = true }

    flavorDimensions += "dist"
    productFlavors {
        // Sideloaded APK with self-updates from the Mac mini.
        create("github") {
            dimension = "dist"
            buildConfigField("String", "UPDATES_URL", "\"https://beta.decadance.me/svitlograf\"")
            buildConfigField("boolean", "DIRECT_BATTERY_REQUEST", "true")
        }
        // Google Play: no self-updates, no restricted permissions.
        create("play") {
            dimension = "dist"
            buildConfigField("String", "UPDATES_URL", "\"\"")
            buildConfigField("boolean", "DIRECT_BATTERY_REQUEST", "false")
        }
    }

    androidResources {
        localeFilters += listOf("en", "uk")
    }

    bundle {
        language { enableSplit = false }
    }

    signingConfigs {
        if (signing.isNotEmpty()) create("release") {
            storeFile = rootProject.file(signing.getProperty("storeFile"))
            storePassword = signing.getProperty("storePassword")
            keyAlias = signing.getProperty("keyAlias")
            keyPassword = signing.getProperty("keyPassword")
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.findByName("release") ?: signingConfigs.getByName("debug")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    testOptions { unitTests.isIncludeAndroidResources = true }
}

dependencies {
    implementation(libs.androidx.work.runtime)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)

    testImplementation(libs.junit)
    testImplementation(libs.json)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.androidx.work.testing)
}

tasks.withType<Test>().configureEach {
    systemProperty("robolectric.dependency.repo.url", "https://maven-central.storage-download.googleapis.com/maven2/")
    systemProperty("robolectric.dependency.repo.id", "gcs-central")
}

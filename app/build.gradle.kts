plugins {
  id("com.android.application")
  id("org.jetbrains.kotlin.plugin.compose")
  id("org.jetbrains.kotlin.plugin.serialization")
}

android {
  namespace = "com.aegissoft.qcybutmod"
  compileSdk {
    version = release(37) {
      minorApiLevel = 2
    }
  }

  defaultConfig {
    applicationId = "com.aegissoft.qcybutmod"
    minSdk = 26
    targetSdk = 37
    versionCode = 200
    versionName = "1.2.0"

    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    vectorDrawables {
      useSupportLibrary = false
    }
  }

  testOptions {
    unitTests.isReturnDefaultValues = true
  }

  signingConfigs {
    getByName("debug") {
      enableV1Signing = false
      enableV2Signing = true
    }
    create("release") {
      enableV1Signing = false
      enableV2Signing = true
      storeFile = signingConfigs.getByName("debug").storeFile
      storePassword = signingConfigs.getByName("debug").storePassword
      keyAlias = signingConfigs.getByName("debug").keyAlias
      keyPassword = signingConfigs.getByName("debug").keyPassword
    }
  }

  buildTypes {
    release {
      isMinifyEnabled = true
      isShrinkResources = true
      isCrunchPngs = false
      signingConfig = signingConfigs.getByName("release")
      proguardFiles(
        getDefaultProguardFile("proguard-android-optimize.txt"),
        "proguard-rules.pro"
      )
    }
    debug {
      applicationIdSuffix = ".debug"
      isDebuggable = true
    }
  }

  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
  }

  buildFeatures {
    compose = true
    buildConfig = true
  }

  packaging {
    resources {
      excludes += "/META-INF/{AL2.0,LGPL2.1}"
    }
  }
}

kotlin {
  compilerOptions {
    jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    freeCompilerArgs.addAll(
      "-opt-in=androidx.compose.material3.ExperimentalMaterial3Api",
      "-opt-in=androidx.compose.foundation.ExperimentalFoundationApi",
      "-opt-in=kotlinx.coroutines.ExperimentalCoroutinesApi"
    )
  }
}

dependencies {
  implementation(platform("androidx.compose:compose-bom:2026.12.00"))

  implementation("androidx.core:core-ktx:1.20.0")
  implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.11.1")
  implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.11.1")
  implementation("androidx.activity:activity-compose:1.13.1")

  implementation("androidx.compose.ui:ui")
  implementation("androidx.compose.ui:ui-graphics")
  implementation("androidx.compose.ui:ui-tooling-preview")
  implementation("androidx.compose.material3:material3")
  implementation("androidx.compose.material:material-icons-extended")
  implementation("androidx.compose.animation:animation")
  implementation("androidx.navigation:navigation-compose:2.10.2")

  debugImplementation("androidx.compose.ui:ui-tooling")
  debugImplementation("androidx.compose.ui:ui-test-manifest")

  implementation("com.google.android.material:material:1.14.0")
  implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.11.0")
  implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.13.0")
  implementation("com.google.code.gson:gson:2.15.0")
  implementation("com.squareup.okhttp3:okhttp:5.5.1")

  // ML Kit Offline AI Translation & Language Identification
  implementation("com.google.mlkit:translate:17.0.3")
  implementation("com.google.mlkit:language-id:17.0.6")

  // Glance for Modern Compose Widgets
  implementation("androidx.glance:glance:1.2.0")
  implementation("androidx.glance:glance-appwidget:1.2.0")
  implementation("androidx.glance:glance-material3:1.2.0")

  testImplementation("junit:junit:4.13.2")
  androidTestImplementation("androidx.test.ext:junit:1.3.0")
  androidTestImplementation("androidx.test.espresso:espresso-core:3.7.0")
}

plugins {
  alias(libs.plugins.android.application)
  // @retrofit
  alias(libs.plugins.kotlin.serialization)
  // @end
  // @hilt
  alias(libs.plugins.ksp)
  alias(libs.plugins.hilt)
  // @end
}

android {
  namespace = "com.example.template"
  compileSdk {
    version = release(37) { minorApiLevel = 2 }
  }

  defaultConfig {
    applicationId = "com.example.template"
    minSdk = 24
    targetSdk = 37
    versionCode = 1
    versionName = "1.0"
  }

  buildTypes {
    release {
      isMinifyEnabled = true
      isShrinkResources = true
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
    }
  }
  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
  }
  buildFeatures {
    viewBinding = true
    // @retrofit
    buildConfig = true
    // @end
  }
}

kotlin {
  jvmToolchain(17)
}

dependencies {
  implementation(libs.androidx.core.ktx)
  implementation(libs.androidx.activity.ktx)
  implementation(libs.androidx.appcompat)
  implementation(libs.androidx.fragment.ktx)
  implementation(libs.androidx.lifecycle.runtime.ktx)
  implementation(libs.androidx.lifecycle.viewmodel.ktx)
  implementation(libs.androidx.navigation.fragment)
  implementation(libs.material)
  implementation(libs.kotlinx.coroutines.android)
  // @hilt

  implementation(libs.hilt.android)
  ksp(libs.hilt.compiler)
  // @end
  // @room

  implementation(libs.room.runtime)
  ksp(libs.room.compiler)
  // @end
  // @datastore

  implementation(libs.androidx.datastore.preferences)
  // @end
  // @coil

  implementation(libs.coil)
  implementation(libs.coil.network.okhttp)
  // @end
  // @retrofit

  implementation(libs.retrofit)
  implementation(libs.retrofit.converter.kotlinx.serialization)
  implementation(libs.okhttp)
  implementation(libs.okhttp.logging.interceptor)
  implementation(libs.kotlinx.serialization.json)
  // @end

  testImplementation(libs.junit)
  testImplementation(libs.kotlinx.coroutines.test)
}

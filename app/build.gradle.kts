plugins { id("com.android.application"); id("org.jetbrains.kotlin.android"); id("org.jetbrains.kotlin.plugin.compose") }
android {
 namespace = "com.tactileband.app"; compileSdk = 35
 defaultConfig { applicationId = "com.tactileband.app"; minSdk = 26; targetSdk = 35; versionCode = 1; versionName = "1.0" }
 val keystorePath = System.getenv("ANDROID_KEYSTORE_PATH")
 val hasReleaseSigning = !keystorePath.isNullOrBlank() &&
  !System.getenv("ANDROID_KEYSTORE_PASSWORD").isNullOrBlank() &&
  !System.getenv("ANDROID_KEY_ALIAS").isNullOrBlank() &&
  !System.getenv("ANDROID_KEY_PASSWORD").isNullOrBlank()
 signingConfigs {
  if (hasReleaseSigning) {
   create("release") {
    storeFile = file(keystorePath!!)
    storePassword = System.getenv("ANDROID_KEYSTORE_PASSWORD")
    keyAlias = System.getenv("ANDROID_KEY_ALIAS")
    keyPassword = System.getenv("ANDROID_KEY_PASSWORD")
   }
  }
 }
 buildTypes {
  release {
   isMinifyEnabled = false
   if (hasReleaseSigning) {
    signingConfig = signingConfigs.getByName("release")
   }
  }
 }
 compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
 kotlinOptions { jvmTarget = "17" }
 buildFeatures { compose = true }
 androidResources { noCompress += listOf("ogg", "wav") }
}
dependencies {
 implementation(platform("androidx.compose:compose-bom:2024.09.00"))
 implementation("androidx.activity:activity-compose:1.9.2")
 implementation("androidx.compose.material3:material3")
 implementation("androidx.compose.ui:ui")
 implementation("androidx.compose.foundation:foundation")
 implementation("androidx.compose.runtime:runtime")
 implementation("androidx.datastore:datastore:1.1.1")
 implementation("androidx.datastore:datastore-preferences:1.1.1")
 implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")
 testImplementation("junit:junit:4.13.2")
}

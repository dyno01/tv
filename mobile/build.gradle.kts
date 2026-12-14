plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }
android {
 namespace = "com.lumora.mobile"
 compileSdk = 35
 defaultConfig { minSdk = 24
 applicationId = "com.lumora.mobile"; targetSdk = 32; versionCode = 2; versionName = "0.2"
 }
 compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
 kotlinOptions { jvmTarget = "17" }
}
dependencies {
 implementation(project(":core"))
 implementation("androidx.media3:media3-exoplayer:1.5.1")
 implementation("androidx.media3:media3-exoplayer-hls:1.5.1")
 implementation("androidx.media3:media3-exoplayer-dash:1.5.1")
 implementation("androidx.media3:media3-ui:1.5.1")
}

plugins { id("com.android.application") }
android {
    namespace = "com.example.utilityhub"
    compileSdk = 36
    defaultConfig { applicationId = "com.example.utilityhub"; minSdk = 24; targetSdk = 35; versionCode = 2; versionName = "2.0-lab1" }
    buildFeatures { viewBinding = false }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_11; targetCompatibility = JavaVersion.VERSION_11 }
}
dependencies {
    implementation("androidx.biometric:biometric:1.1.0")
    implementation("androidx.activity:activity:1.10.1")
}

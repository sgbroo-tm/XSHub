plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "com.rushop.ps5hub"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.rushop.ps5hub"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }
}

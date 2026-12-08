plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "com.flashbreak.duosplit"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.flashbreak.duosplit"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }
}

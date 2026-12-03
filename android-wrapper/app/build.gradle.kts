plugins {
    id("com.android.application")
}
android {
    namespace = "ai.storyteller.photocraft.android"
    compileSdk = 35
    defaultConfig {
        applicationId = "ai.storyteller.photocraft.android"
        minSdk = 28
        targetSdk = 35
        versionCode = 2
        versionName = "0.23.1-web2"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

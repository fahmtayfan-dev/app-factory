plugins { id("com.android.application") }

android {
    namespace = "com.zeyad.appfactory"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.zeyad.appfactory"
        minSdk = 24
        targetSdk = 35
        versionCode = 3
        versionName = "1.0.3"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

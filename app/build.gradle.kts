plugins { id("com.android.application") }

android {
    namespace = "com.zeyad.appfactory"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.zeyad.appfactory"
        minSdk = 24
        targetSdk = 35
        versionCode = 12
        versionName = "1.2.0"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

plugins { id("com.android.application") version "8.9.2" }
val storePath = providers.environmentVariable("ANDROID_KEYSTORE").orNull
android {
    namespace = "os.wurad.smoke"
    compileSdk = 35
    defaultConfig {
        applicationId = "os.wurad.smoke"
        minSdk = 29
        targetSdk = 35
        versionCode = providers.gradleProperty("smokeCode").orNull?.toInt() ?: 2
        versionName = providers.gradleProperty("smokeVersion").orNull ?: "1.1.0"
    }
    signingConfigs {
        if (storePath != null) create("distribution") {
            storeFile = file(storePath)
            storePassword = System.getenv("ANDROID_STORE_PASSWORD")
            keyAlias = System.getenv("ANDROID_KEY_ALIAS")
            keyPassword = System.getenv("ANDROID_KEY_PASSWORD")
        }
    }
    buildTypes { release { signingConfig = signingConfigs.findByName("distribution") } }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
}

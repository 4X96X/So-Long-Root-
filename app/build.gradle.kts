plugins {
    id("com.android.application") version "8.5.2"
}

android {
    namespace = "com.solongroot.app"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.solongroot.app"
        minSdk = 29
        targetSdk = 34
        versionCode = 21
        versionName = "1.20"
    }
    buildTypes {
        release { signingConfig = signingConfigs.getByName("debug") }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    testImplementation("junit:junit:4.13.2")
}

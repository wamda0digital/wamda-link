// libsu core 6.0.0 (Apache-2.0) from github.com/topjohnwu/libsu, vendored because jitpack is not reachable here.
plugins {
    id("com.android.library")
}

android {
    namespace = "com.topjohnwu.superuser"
    compileSdk {
        version = release(37)
    }
    defaultConfig {
        minSdk = 24
        consumerProguardFiles("proguard-rules.pro")
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    compileOnly("androidx.annotation:annotation:1.6.0")
}

// Android Auto receiver engine for Wamda Link.
// Adapted from DiAuto 0.3.12 (github.com/shihabal3amri/DiAuto), itself a fork of
// Open Headunit / Headunit Revived. AGPL-3.0: see LICENSE-AGPL-3.0.txt and THIRD_PARTY.md.
plugins {
    id("com.android.library")
}

android {
    namespace = "com.andrerinas.openheadunit"
    compileSdk {
        version = release(37)
    }
    ndkVersion = "29.0.14206865"

    defaultConfig {
        minSdk = 24
        consumerProguardFiles("proguard-project.txt")
        // Library modules do not generate these. The engine reads them for About and reports.
        buildConfigField("String", "APPLICATION_ID", "\"com.wamda.link\"")
        buildConfigField("String", "VERSION_NAME", "\"0.4.1\"")
        buildConfigField("int", "VERSION_CODE", "57")
        buildConfigField("String", "AVAILABLE_LOCALES", "\"${availableLocales().joinToString(",")}\"")
        externalNativeBuild {
            cmake {
                cppFlags("")
            }
        }
    }

    buildFeatures {
        buildConfig = true
        aidl = true // Shizuku
    }

    externalNativeBuild {
        cmake {
            path("src/main/cpp/CMakeLists.txt")
            version = "3.22.1"
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    lint {
        abortOnError = false
        disable += "PackagedPrivateKey"
    }

    testOptions {
        unitTests.isIncludeAndroidResources = true
    }
}

fun availableLocales(): List<String> =
    file("src/main/res").listFiles { f ->
        f.isDirectory && f.name.startsWith("values-") && f.resolve("strings.xml").exists() &&
            !f.name.matches(Regex("values-(night|land|port|v\\d+|[whsml]\\d+).*"))
    }?.map { it.name.removePrefix("values-") }?.sorted() ?: emptyList()

dependencies {
    implementation("org.conscrypt:conscrypt-android:2.5.3")
    implementation("com.google.protobuf:protobuf-java:3.25.1")
    implementation("androidx.activity:activity-ktx:1.8.2")
    implementation("androidx.fragment:fragment-ktx:1.6.2")
    implementation("androidx.media:media:1.6.0")
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    implementation("com.google.android.material:material:1.10.0")
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("androidx.startup:startup-runtime:1.1.1")
    implementation("com.google.android.gms:play-services-nearby:19.3.0")
    implementation("androidx.lifecycle:lifecycle-extensions:2.2.0")
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.6.2")
    implementation("androidx.multidex:multidex:2.0.1")
    implementation("androidx.navigation:navigation-fragment-ktx:2.3.5")
    implementation("androidx.navigation:navigation-ui-ktx:2.3.5")
    implementation("com.linkedin.dexmaker:dexmaker:2.28.3")
    implementation("com.github.bumptech.glide:glide:4.16.0")
    implementation("com.google.zxing:core:3.5.3")
    implementation("dev.rikka.shizuku:api:13.1.5")
    implementation("dev.rikka.shizuku:provider:13.1.5")
    implementation(project(":androidauto-contract"))
    implementation(project(":androidauto-libsu"))

    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.17")
}

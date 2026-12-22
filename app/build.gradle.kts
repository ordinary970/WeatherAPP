plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.wujiawei.weather"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        applicationId = "com.wujiawei.weather"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
        // Windows 中文系统 javac 默认 GBK，必须强制 UTF-8，否则中文常量串进 APK 就乱码
        encoding = "UTF-8"
    }
}

dependencies {
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.material)
    implementation(libs.swiperefreshlayout)
    implementation(libs.viewpager2)
    implementation(libs.lifecycle.viewmodel)
    implementation(libs.lifecycle.livedata)
    implementation(libs.okhttp)
    implementation(libs.room.runtime)
    annotationProcessor(libs.room.compiler)
    // JVM 单测用的真实 org.json 实现：android.jar 里的版本在单测中是空桩（方法直接抛异常）
    testImplementation(libs.junit)
    testImplementation(libs.org.json)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
}

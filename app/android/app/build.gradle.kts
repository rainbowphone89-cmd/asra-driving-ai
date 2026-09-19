val kakaoNativeAppKey = providers.gradleProperty("ASRA_KAKAO_NATIVE_APP_KEY").orElse("").get()
val kakaoUserKey = providers.gradleProperty("ASRA_KAKAO_USER_KEY").orElse("asra-debug-user").get()\nval kakaoRestApiKey = providers.gradleProperty("ASRA_KAKAO_REST_API_KEY").orElse("").get()

plugins {
    id("com.android.application")
}

android {
    namespace = "com.rainbowphone89.asra"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.rainbowphone89.asra"
        minSdk = 26
        targetSdk = 36
        versionCode = 8
        versionName = "0.2.1"

        buildConfigField("String", "KAKAO_NATIVE_APP_KEY", "\"$kakaoNativeAppKey\"")
        buildConfigField("String", "KAKAO_USER_KEY", "\"$kakaoUserKey\"")\n        buildConfigField("String", "KAKAO_REST_API_KEY", "\"$kakaoRestApiKey\"")
    }

    buildFeatures {
        buildConfig = true
        viewBinding = true
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation("androidx.appcompat:appcompat:1.8.0")
    implementation("androidx.constraintlayout:constraintlayout:2.2.2")
    implementation("com.kakaomobility.knsdk:knsdk_ui:1.12.8-hotfix02")
}

val kakaoNativeAppKey = providers.gradleProperty("ASRA_KAKAO_NATIVE_APP_KEY").orElse("").get()
val kakaoUserKey = providers.gradleProperty("ASRA_KAKAO_USER_KEY").orElse("asra-debug-user").get()
val kakaoRestApiKey = providers.gradleProperty("ASRA_KAKAO_REST_API_KEY").orElse("").get()
val modelInterpreterUrl = providers.gradleProperty("ASRA_MODEL_INTERPRETER_URL").orElse("").get()
val modelInterpreterDevToken = providers.gradleProperty("ASRA_MODEL_INTERPRETER_DEV_TOKEN").orElse("").get()
val manualDebugSigning = providers.gradleProperty("ASRA_MANUAL_DEBUG_SIGNING").orElse("false").get().toBoolean()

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
        versionCode = 54
        versionName = "0.6.3-conversation-mvp-weather-optional"

        buildConfigField("String", "KAKAO_NATIVE_APP_KEY", "\"$kakaoNativeAppKey\"")
        buildConfigField("String", "KAKAO_USER_KEY", "\"$kakaoUserKey\"")
        buildConfigField("String", "KAKAO_REST_API_KEY", "\"$kakaoRestApiKey\"")
        buildConfigField("String", "MODEL_INTERPRETER_URL", "\"$modelInterpreterUrl\"")
        buildConfigField("String", "MODEL_INTERPRETER_DEV_TOKEN", "\"$modelInterpreterDevToken\"")
    }

    buildFeatures {
        buildConfig = true
        viewBinding = true
    }

    buildTypes {
        debug {
            if (manualDebugSigning) {
                signingConfig = null
            }
        }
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
    implementation("io.github.webrtc-sdk:android:150.7871.01")
    implementation("androidx.appcompat:appcompat:1.8.0")
    implementation("androidx.constraintlayout:constraintlayout:2.2.2")
    implementation("com.kakaomobility.knsdk:knsdk_ui:1.12.8-hotfix02")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.13")
    testImplementation("org.mockito:mockito-core:5.12.0")
}

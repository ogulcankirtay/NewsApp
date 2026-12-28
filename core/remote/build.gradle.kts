import java.util.Properties

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "com.oglcnkrty.core.remote"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        minSdk = 24

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // The key is read from local.properties, which is never committed.
        val localProperties = Properties().apply {
            val content = providers.fileContents(
                rootProject.layout.projectDirectory.file("local.properties")
            ).asText.orNull
            if (content != null) load(content.reader())
        }
        val gnewsApiKey = localProperties.getProperty("gnews.apiKey", "").trim()
        buildConfigField("String", "GNEWS_API_KEY", "\"$gnewsApiKey\"")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        buildConfig = true
    }
}

kotlin {
    compilerOptions {
        jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_11
    }
}

dependencies {
    //Libraries ====================================================================================
    implementation(libs.serialization.kxSerialization)
    implementation(libs.koin.core)
    api(libs.network.ktorClient.core)
    implementation(libs.network.ktorClient.okhttp)
}

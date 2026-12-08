import java.util.Properties
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "au.curatedtech.musictheorymaster"
    compileSdk = 36

    val keystorePropsFile = rootProject.file("keystore.properties")
    val keystoreProps = Properties().apply {
        if (keystorePropsFile.isFile) {
            keystorePropsFile.inputStream().use { load(it) }
        }
    }
    val customAppId = (keystoreProps.getProperty("applicationId")
        ?: System.getenv("MTM_APPLICATION_ID"))?.trim().orEmpty()
    val storePrivacyPolicyUrl = (keystoreProps.getProperty("privacyPolicyUrl")
        ?: System.getenv("MTM_PRIVACY_POLICY_URL"))?.trim().orEmpty()
        .replace("\\", "\\\\")
        .replace("\"", "\\\"")

    defaultConfig {
        applicationId = customAppId.ifEmpty { "org.solfecraft.musictheory" }
        minSdk = 26
        targetSdk = 36
        versionCode = 2
        versionName = "1.0.0"

        buildConfigField("String", "STORE_PRIVACY_POLICY_URL", "\"$storePrivacyPolicyUrl\"")
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    val uploadStorePath = (keystoreProps.getProperty("storeFile")
        ?: System.getenv("MTM_UPLOAD_STORE_FILE"))?.trim().orEmpty()
    val uploadStorePass = (keystoreProps.getProperty("storePassword")
        ?: System.getenv("MTM_UPLOAD_STORE_PASSWORD"))?.trim().orEmpty()
    val uploadKeyAlias = (keystoreProps.getProperty("keyAlias")
        ?: System.getenv("MTM_UPLOAD_KEY_ALIAS"))?.trim().orEmpty()
    val uploadKeyPass = (keystoreProps.getProperty("keyPassword")
        ?: System.getenv("MTM_UPLOAD_KEY_PASSWORD"))?.trim().orEmpty()
    val hasUploadSigning = uploadStorePath.isNotEmpty() &&
        file(uploadStorePath).isFile &&
        uploadStorePass.isNotEmpty() &&
        uploadKeyAlias.isNotEmpty() &&
        uploadKeyPass.isNotEmpty()

    signingConfigs {
        if (hasUploadSigning) {
            create("release") {
                storeFile = file(uploadStorePath)
                storePassword = uploadStorePass
                keyAlias = uploadKeyAlias
                keyPassword = uploadKeyPass
                enableV1Signing = true
                enableV2Signing = true
                enableV3Signing = true
                enableV4Signing = false
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            ndk {
                debugSymbolLevel = "SYMBOL_TABLE"
            }
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            if (hasUploadSigning) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    packaging {
        jniLibs {
            useLegacyPackaging = false
        }
    }
}

dependencyLocking {
    lockAllConfigurations()
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.work.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)

    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.rules)
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

// To try it against a preview build of Recompa: -PrecompaPackage=io.github.kalasyan.recompa.hub
val recompaPackage = providers.gradleProperty("recompaPackage").getOrElse("io.github.kalasyan.recompa")

android {
    namespace = "io.github.kalasyan.recompa.sdk.sample"
    compileSdk = 35

    defaultConfig {
        applicationId = "io.github.kalasyan.recompa.sdk.sample"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0"
        buildConfigField("String", "RECOMPA_PACKAGE", "\"$recompaPackage\"")
        buildConfigField("String", "PORT_ID", "\"${providers.gradleProperty("portId").getOrElse("recompa-sdk-sample")}\"")
        manifestPlaceholders["recompaPackage"] = recompaPackage
    }

    // -PsampleKeystore=other.jks signs it with another key, to see Recompa refuse it (signer_mismatch).
    providers.gradleProperty("sampleKeystore").orNull?.let { path ->
        signingConfigs {
            create("other") {
                storeFile = file(path)
                storePassword = "android"
                keyAlias = "other"
                keyPassword = "android"
            }
        }
        buildTypes.getByName("debug").signingConfig = signingConfigs.getByName("other")
    }

    buildFeatures { buildConfig = true }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(project(":sdk"))
}

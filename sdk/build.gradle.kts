plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    `maven-publish`
}

group = "com.github.kalasyan"
version = providers.gradleProperty("sdkVersion").getOrElse("0.1.0")

android {
    namespace = "io.github.kalasyan.recompa.sdk"
    compileSdk = 35

    defaultConfig {
        minSdk = 24
        consumerProguardFiles("consumer-rules.pro")
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    publishing {
        singleVariant("release") {
            withSourcesJar()
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(libs.androidx.annotation)
    // Only for pickAssetContract(): ports that use AndroidX Activity already have it.
    compileOnly(libs.androidx.activity)
    testImplementation(libs.junit)
}

publishing {
    publications {
        create<MavenPublication>("release") {
            groupId = "com.github.kalasyan"
            artifactId = "recompa-sdk"
            version = project.version.toString()
            afterEvaluate { from(components["release"]) }
            pom {
                name.set("recompa-sdk")
                description.set("Lets an Android port receive the game files the player checked in Recompa.")
                url.set("https://recompa.app/sdk/")
                licenses {
                    license {
                        name.set("Apache License 2.0")
                        url.set("https://www.apache.org/licenses/LICENSE-2.0")
                    }
                }
            }
        }
    }
}

plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.closetcanvas"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.closetcanvas"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildFeatures{
        viewBinding = true
    }

    sourceSets {
        getByName("main") {
            res.directories.addAll(
                listOf(
                    "src/main/res/layouts/main",
                    "src/main/res/layouts/homes",
                    "src/main/res/layouts/style",
                    "src/main/res/layouts/outfits",
                    "src/main/res/layouts/items",
                    "src/main/res/layouts/dialogs",
                    "src/main/res"
                )
            )
        }
    }
}

dependencies {
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)

    implementation(libs.room.runtime)
    annotationProcessor(libs.room.compiler)
    implementation(libs.mlkit.subject.segmentation)
    implementation(libs.exifinterface)
}
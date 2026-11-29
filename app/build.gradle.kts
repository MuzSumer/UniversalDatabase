plugins {
    alias(libs.plugins.android.application)
    //id("com.android.library")
}

android {
    namespace = "org.universal.database"
    compileSdk = 36

    defaultConfig {
        applicationId = "org.universal.database"
        minSdk = 26

        targetSdk = 36
        versionCode = 127
        versionName = "1.27"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        //viewBinding = true
    }
}

dependencies {

    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.constraintlayout)
    implementation(libs.lifecycle.livedata.ktx)
    implementation(libs.lifecycle.viewmodel.ktx)
    implementation(libs.navigation.fragment)
    implementation(libs.navigation.ui)
    implementation(libs.preference)
    implementation(libs.fragment)
    implementation(libs.gridlayout)
    implementation(libs.recyclerview)


    //implementation(files("libs/universal_model.aar"))
    implementation("com.caverock:androidsvg:1.4") // SVG

    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}

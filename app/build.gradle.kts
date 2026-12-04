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
        versionCode = 194
        versionName = "1.94"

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

    implementation(project(":universal_model"))

    // implementation("com.github.MuzSumer:UniversalDatabase:1.1.1")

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
    implementation(libs.androidsvg) // SVG

}

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.detekt)
}
android {
    namespace = "cz.banger.fit.next"
    compileSdk = 36
    defaultConfig {
        applicationId = "cz.banger.fit.next"
        minSdk = 28
        targetSdk = 36
        versionCode = 1
        versionName = "0.0.1-foundation"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    buildTypes {
        debug {
            applicationIdSuffix = ".dev"
            resValue("string", "app_name", "BANGER FIT DEV")
        }
        create("qa") {
            initWith(getByName("debug"))
            applicationIdSuffix = ".qa"
            matchingFallbacks += listOf("debug")
            resValue("string", "app_name", "BANGER FIT QA")
        }
        release {
            isMinifyEnabled = false
            resValue("string", "app_name", "BANGER FIT")
        }
    }
    buildFeatures { compose = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
kotlin { jvmToolchain(17) }
dependencies {
    implementation(project(":feature:home"))
    implementation(project(":core:designsystem"))
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.material3)
    implementation(libs.activity.compose)
    androidTestImplementation(platform(libs.compose.bom))
    androidTestImplementation(libs.compose.ui.test)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.runner)
    debugImplementation(libs.compose.test.manifest)
}

detekt {
    buildUponDefaultConfig = true
    config.setFrom(rootProject.files("tools/quality/detekt.yml"))
}

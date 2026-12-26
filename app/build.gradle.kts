plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }
val versionNameText = file("../VERSION").readText().trim()
val (vMajor, vMinor, vPatch) = versionNameText.split(".").map { it.toInt() }
android {
    namespace = "ro.ibaciu.concursier"
    compileSdk = 34
    defaultConfig {
        applicationId = "ro.ibaciu.concursier"
        minSdk = 26; targetSdk = 34
        versionCode = vMajor * 10000 + vMinor * 100 + vPatch
        versionName = versionNameText
    }
    buildTypes { release { isMinifyEnabled = false } }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    kotlinOptions { jvmTarget = "17" }
}

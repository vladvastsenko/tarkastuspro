import java.security.KeyFactory
import java.security.interfaces.RSAPublicKey
import java.security.spec.X509EncodedKeySpec
import java.util.Base64

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.serialization")
    id("org.jetbrains.kotlin.plugin.compose")
}

val preview = providers.gradleProperty("offlinePreview").orNull == "true"
val playRelease = providers.gradleProperty("proPlayRelease").orNull == "true"
val playValidation = providers.gradleProperty("proPlayValidation").orNull == "true"
val playCandidate = playRelease || playValidation
// This one-way verifier is intentionally public in the shipped app; the review code is not.
// A separately generated high-entropy Pro code is supplied privately to Google Play reviewers.
val proReviewDigest = "2f9433fb8cd9cc7f55f2e6189b473332cc411c00d3c1a71f31e10cfe85808c38"
require(!playCandidate || Regex("[a-f0-9]{64}").matches(proReviewDigest)) { "Invalid Pro review verifier." }
require(!playRelease || !playValidation) { "Select either a signed Play release or an unsigned validation build." }
require(!playCandidate || !preview) { "Play builds cannot use offlinePreview." }
val checkout = !preview && (playCandidate || providers.gradleProperty("premiumCheckout").orNull == "true")
val developerTest = !preview && providers.gradleProperty("proDeveloperTest").orNull == "true"
val license = providers.gradleProperty("proPlayLicenseKey").orElse(providers.environmentVariable("PRO_PLAY_LICENSE_KEY")).orElse("").get().filterNot(Char::isWhitespace)
require(!developerTest || !checkout) { "Private Pro test and Play checkout builds are mutually exclusive." }
require(!checkout || runCatching {
    val key = KeyFactory.getInstance("RSA").generatePublic(
        X509EncodedKeySpec(Base64.getDecoder().decode(license))) as RSAPublicKey
    key.modulus.bitLength() >= 2048
}.getOrDefault(false)) { "Set proPlayLicenseKey to the app-specific public RSA key from Play Console." }
val productionAds = !preview && !developerTest && (playCandidate || providers.gradleProperty("productionAds").orNull == "true")

val cloudKeystorePath = System.getenv("CLOUD_KEYSTORE_PATH")
val cloudKeystorePassword = System.getenv("CLOUD_KEYSTORE_PASSWORD")
val cloudKeyAlias = System.getenv("CLOUD_KEY_ALIAS")
val hasSigningKey = !cloudKeystorePath.isNullOrBlank() &&
    !cloudKeystorePassword.isNullOrBlank() && !cloudKeyAlias.isNullOrBlank()
require(!playRelease || hasSigningKey) { "Missing permanent Tarkastus Pro release signing configuration." }
require(!playValidation || !hasSigningKey) { "Validation builds must not use a distribution key." }

android {
    namespace = "fi.vladi.valvontapoytakirja"
    compileSdk = 36

    // AppLanguage selects a language independently of Android's device locales.
    // Keep every translation installed on Play devices, including offline.
    bundle {
        language {
            enableSplit = false
        }
    }

    defaultConfig {
        applicationId = "fi.vladi.tarkastuspro"
        minSdk = 26
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        targetSdk = 36
        versionCode = if (playCandidate) 21 else 4
        versionName = if (playCandidate) "0.1.20" else if (preview) "0.1.0-preview" else "0.1.3-sync-test"
        buildConfigField("boolean", "OFFLINE_PREVIEW", preview.toString())
        buildConfigField("boolean", "PREMIUM_CHECKOUT_ENABLED", checkout.toString())
        buildConfigField("String", "PLAY_LICENSE_KEY", if (checkout) "\"$license\"" else "\"\"")
        buildConfigField("boolean", "PRO_DEVELOPER_TEST", "false")
        buildConfigField("boolean", "PRO_REVIEW_ENABLED", "false")
        buildConfigField("String", "PRO_REVIEW_CODE_SHA256", "\"\"")
        manifestPlaceholders["cloudAdMobAppId"] = if (!preview) "ca-app-pub-5274592019802045~8794033040" else "ca-app-pub-3940256099942544~3347511713"
        buildConfigField("String", "CLOUD_BANNER_ID", if (productionAds) "\"ca-app-pub-5274592019802045/8126597447\"" else "\"ca-app-pub-3940256099942544/6300978111\"")
        buildConfigField("String", "PDF_INTERSTITIAL_ID", if (productionAds) "\"ca-app-pub-5274592019802045/5968879955\"" else "\"ca-app-pub-3940256099942544/1033173712\"")
    }

    if (hasSigningKey) {
        signingConfigs.create("cloud") {
            storeFile = file(requireNotNull(cloudKeystorePath))
            storePassword = cloudKeystorePassword
            keyAlias = cloudKeyAlias
            keyPassword = cloudKeystorePassword
        }
        buildTypes.getByName("debug").signingConfig = signingConfigs.getByName("cloud")
    }

    buildTypes.getByName("release") {
        isMinifyEnabled = true
        isShrinkResources = true
        proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
        if (playCandidate) {
            buildConfigField("boolean", "PRO_REVIEW_ENABLED", "true")
            buildConfigField("String", "PRO_REVIEW_CODE_SHA256", "\"$proReviewDigest\"")
        }
        if (playRelease) signingConfig = signingConfigs.getByName("cloud")
    }

    testOptions {
        unitTests.isIncludeAndroidResources = true
        unitTests.all {
            it.systemProperty("robolectric.dependency.repo.url", "https://maven-central.storage-download.googleapis.com/maven2")
        }
    }

    buildTypes.getByName("debug").buildConfigField("boolean", "PRO_DEVELOPER_TEST", developerTest.toString())

    buildFeatures {
        compose = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

androidComponents {
    // Nobody can produce a generic release variant with preview ads or checkout disabled.
    beforeVariants(selector().withBuildType("release")) { builder ->
        builder.enable = playCandidate
    }
}

dependencies {
    androidTestImplementation("androidx.test:runner:1.6.2")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test.espresso:espresso-intents:3.6.1")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.14.1")
    implementation(project(":tarkastus"))
    implementation("com.android.billingclient:billing:8.1.0")
    implementation("com.google.android.gms:play-services-ads:24.7.0")
    implementation("com.google.android.ump:user-messaging-platform:3.2.0")
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.documentfile:documentfile:1.0.1")
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation("androidx.biometric:biometric:1.1.0")
    // Firebase previously brought in a newer FragmentActivity transitively. The legacy 1.2.5
    // version rejects ActivityResultRegistry request codes before a photo/camera/Drive UI opens.
    implementation("androidx.fragment:fragment:1.5.7")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")

    val composeBom = platform("androidx.compose:compose-bom:2025.02.00")
    implementation(composeBom)
    androidTestImplementation(composeBom)
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-test-manifest")

    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    debugImplementation("androidx.compose.ui:ui-tooling")

    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3")
}

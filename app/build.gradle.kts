import java.io.File
import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("kotlin-parcelize")
    id("com.google.gms.google-services")
}

val keystoreProperties = Properties()
val keystorePropertiesFile = rootProject.file("keystore.properties")
if (keystorePropertiesFile.exists()) {
    keystorePropertiesFile.inputStream().use { keystoreProperties.load(it) }
}

fun signingProp(propertyName: String, envName: String): String {
    val fromEnv = System.getenv(envName)
    if (!fromEnv.isNullOrBlank()) {
        return fromEnv
    }
    return keystoreProperties.getProperty(propertyName)?.trim().orEmpty()
}

fun releaseStoreFile(): File? {
    val path = signingProp("storeFile", "STORE_FILE")
    if (path.isBlank()) {
        return null
    }
    val direct = File(path)
    return if (direct.isAbsolute) direct else rootProject.file(path)
}

android {
    namespace = "com.yallasevapartner"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.yallasevapartner"
        minSdk = 24
        targetSdk = 36
        versionCode = 11
        versionName = "1.10"
        setProperty("archivesBaseName", "YallaSevaPartner")
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildFeatures{
        viewBinding=true
        buildConfig = true
    }

    signingConfigs {
        create("release") {
            releaseStoreFile()?.let { storeFile = it }
            storePassword = signingProp("storePassword", "STORE_PASSWORD")
            keyAlias = signingProp("keyAlias", "KEY_ALIAS")
            keyPassword = signingProp("keyPassword", "KEY_PASSWORD")
        }
    }

    buildTypes {
        release {
            signingConfig = signingConfigs.getByName("release")
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    kotlinOptions {
        jvmTarget = "1.8"
    }
}

dependencies {

    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.11.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    implementation("androidx.activity:activity:1.8.0")
    implementation("com.google.firebase:firebase-messaging-ktx:23.4.1")
//    implementation(files("libs\\agora-rtc-sdk.jar"))
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")


//my dependencies only 7

    //firebase
    implementation(platform("com.google.firebase:firebase-bom:32.8.1"))
    implementation("com.google.firebase:firebase-analytics")

    implementation("com.google.android.gms:play-services-location:21.0.1")
    implementation("com.google.android.libraries.places:places:3.5.0")
    implementation("androidx.swiperefreshlayout:swiperefreshlayout:1.1.0")

    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.11.0")

    //country code picker
    implementation("com.hbb20:ccp:2.5.0")
    implementation("com.googlecode.libphonenumber:libphonenumber:8.12.25")

    //circular image view
    //implementation("de.hdodenhof:circleimageview:3.1.0")

    //sdp unit
    implementation("com.intuit.sdp:sdp-android:1.1.0")

    //Glide
    implementation("com.github.bumptech.glide:glide:4.12.0")
    annotationProcessor("com.github.bumptech.glide:compiler:4.12.0")

    //Curved bottom navigation
    implementation("np.com.susanthapa:curved_bottom_navigation:0.6.5")

    //Bar Chart
    implementation("com.github.PhilJay:MPAndroidChart:v3.1.0")

    //aws database storage
    implementation("com.amazonaws:aws-android-sdk-s3:2.22.0") // Use the latest version
    implementation("com.amplifyframework:core:2.13.2")


    //agora
    implementation("io.agora.rtc:voice-sdk:4.3.1")
    implementation("io.agora.rtc:chat-sdk:1.2.1")
    implementation("commons-codec:commons-codec:1.15")
    implementation("io.agora.rtc:chat-uikit:1.2.0")

    //shimmer effect
    implementation("com.facebook.shimmer:shimmer:0.5.0")

    //image cropper
    implementation("com.github.yalantis:ucrop:2.2.6")
    //exoplayer
    implementation("com.google.android.exoplayer:exoplayer:2.19.1")


    //razorpay payment gateway
    implementation("com.razorpay:checkout:1.6.33")

    //lottie animation
    implementation("com.airbnb.android:lottie:6.0.0")
}

tasks.register("signingFingerprints") {
    group = "signing"
    description = "Write release SHA1 and SHA256 into app/build/outputs/signing-fingerprints.txt"
    doLast {
        writeSigningFingerprints()
    }
}

tasks.matching { it.name == "assembleRelease" || it.name == "bundleRelease" }.configureEach {
    doFirst {
        val store = releaseStoreFile()
        if (store == null || !store.exists()) {
            throw GradleException("Release keystore not found. Add keystore.properties, or the ANDROID_* GitHub secrets.")
        }
    }
}

fun writeSigningFingerprints() {
    val store = releaseStoreFile()
    if (store == null || !store.exists()) {
        throw GradleException("Release keystore not found. Add keystore.properties, or the ANDROID_* GitHub secrets.")
    }
    val alias = signingProp("keyAlias", "KEY_ALIAS")
    val storePassword = signingProp("storePassword", "STORE_PASSWORD")
    if (alias.isBlank() || storePassword.isBlank()) {
        throw GradleException("Release key alias or store password is missing.")
    }
    val keytoolName = if (System.getProperty("os.name").startsWith("Windows")) "keytool.exe" else "keytool"
    val keytool = File(System.getProperty("java.home"), "bin/$keytoolName")
    val process = ProcessBuilder(
        keytool.absolutePath,
        "-list",
        "-v",
        "-keystore",
        store.absolutePath,
        "-alias",
        alias,
        "-storepass",
        storePassword
    ).redirectErrorStream(true).start()
    val output = process.inputStream.bufferedReader().readText()
    if (process.waitFor() != 0) {
        val message = output.lineSequence().firstOrNull { it.contains("keytool error") }
            ?: "Could not read the release certificate."
        throw GradleException(message)
    }
    fun fingerprint(label: String): String {
        val match = Regex("""$label:\s*([0-9A-Fa-f:]+)""").find(output)
        return match?.groupValues?.get(1)?.uppercase()
            ?: throw GradleException("$label was not found in the certificate.")
    }
    val text = "SHA1\n${fingerprint("SHA1")}\n\nSHA256\n${fingerprint("SHA256")}\n"
    val outFile = project.layout.buildDirectory.file("outputs/signing-fingerprints.txt").get().asFile
    outFile.parentFile.mkdirs()
    outFile.writeText(text)
    println(text)
}
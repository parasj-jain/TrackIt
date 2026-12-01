import java.io.FileInputStream
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    id("com.google.devtools.ksp")
    id("com.google.dagger.hilt.android")
    id("com.google.gms.google-services")
    id("com.google.firebase.crashlytics")
    id("jacoco")
}

// 1. Load local.properties
val localProperties = Properties().apply {
    val localPropertiesFile = rootProject.file("local.properties")
    if (localPropertiesFile.exists()) {
        load(FileInputStream(localPropertiesFile))
    }
}

// 2. Helper function to check sources in order: local.properties -> System Env -> Gradle Prop -> Fallback
fun getSecret(key: String, defaultValue: String = ""): String {
    val rawValue = localProperties.getProperty(key)
        ?: System.getenv(key)
        ?: (project.findProperty(key) as? String)
    if (rawValue.isNullOrBlank()) return defaultValue
    return rawValue.trim().removeSurrounding("\"").removeSurrounding("'")
}

val requiredReleaseKeys = listOf(
    "BASE_URL",
    "WEBSITE_URL",
    "TERM_CONDITION_URL",
    "POLICIES_URL",
    "SHARED_PREF_NAME",
    "GOOGLE_SIGN_IN_CLIENT_ID"
)

fun isPlaceholderSecret(value: String): Boolean {
    if (value.isBlank()) return true
    val lower = value.lowercase()
    return lower == "default_key" || lower.contains("your-") || lower.contains("your_") || lower.contains(
        "example.com"
    ) || lower.contains("localhost")
}


android {
    namespace = "com.paras.trackit"
    compileSdk = 37

    val versionCodeVal =
        when (val prop = project.findProperty("VERSION_CODE") ?: System.getenv("VERSION_CODE")) {
            is Number -> prop.toInt()
            is String -> prop.toIntOrNull() ?: 1
            else -> 1
        }

    val versionNameVal =
        (project.findProperty("VERSION_NAME") ?: System.getenv("VERSION_NAME"))?.toString() ?: "1.0"

    defaultConfig {
        applicationId = "com.paras.trackit"
        minSdk = 26
        targetSdk = 35
        versionCode = versionCodeVal
        versionName = versionNameVal
        manifestPlaceholders["appName"] = "TrackIt"

        buildConfigField(
            "String",
            "BASE_URL",
            "\"${getSecret("BASE_URL", "https://example.com/")}\""
        )
        buildConfigField(
            "String",
            "WEBSITE_URL",
            "\"${getSecret("WEBSITE_URL", "https://example.com/")}\""
        )
        buildConfigField(
            "String",
            "TERM_CONDITION_URL",
            "\"${getSecret("TERM_CONDITION_URL", "https://example.com/")}\""
        )
        buildConfigField(
            "String",
            "POLICIES_URL",
            "\"${getSecret("POLICIES_URL", "https://example.com/")}\""
        )
        buildConfigField(
            "String",
            "SHARED_PREF_NAME",
            "\"${getSecret("SHARED_PREF_NAME", "trackit_pref")}\""
        )
        buildConfigField(
            "String",
            "GOOGLE_SIGN_IN_CLIENT_ID",
            "\"${getSecret("GOOGLE_SIGN_IN_CLIENT_ID", "default_key")}\""
        )

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        create("release") {
            val storeFilePath = getSecret("RELEASE_STORE_FILE")
            if (storeFilePath.isNotBlank() && file(storeFilePath).exists()) {
                storeFile = file(storeFilePath)
                storePassword = getSecret("RELEASE_STORE_PASSWORD")
                keyAlias = getSecret("RELEASE_KEY_ALIAS")
                keyPassword = getSecret("RELEASE_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        debug {
            isDebuggable = true
            enableUnitTestCoverage = true
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
            manifestPlaceholders["appName"] = "TrackIt-D"
            signingConfig = signingConfigs.getByName("debug")
        }
        release {
            isDebuggable = false
            isMinifyEnabled = true
            isShrinkResources = true
            manifestPlaceholders["appName"] = "TrackIt"
            signingConfig = signingConfigs.getByName("release")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    lint {
        abortOnError = true
        checkReleaseBuilds = true
        ignoreWarnings = false
        explainIssues = true
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)

    // Compose
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)

    // Hilt
    implementation(libs.hilt.android)
    ksp(libs.hilt.android.ksp)

    // Compose Navigation
    implementation(libs.androidx.navigation.compose)
    implementation(libs.hilt.navigation)

    // Coil for image loading
    implementation(libs.coil.compose)
    implementation(libs.coil.compose.svg)

    // Retrofit core
    implementation(libs.retrofit)
    implementation(libs.converter.gson)

    // Okhttp logging lib
    implementation(libs.okhttp)

    // Gson
    implementation(libs.gson)

    // Compose Chart
    implementation (libs.compose.charts)

    // Icons
    implementation(libs.androidx.compose.material.icons.core)

    // Shimmer
    implementation(libs.compose.shimmer)

    // Bottom Navigation

    // Security Crypto (EncryptedSharedPreferences) & Biometric
    implementation(libs.androidx.security.crypto)
    implementation(libs.androidx.biometric)

    // Paging3
    implementation(libs.androidx.paging.runtime)
    implementation(libs.androidx.paging.compose)

    // Timber
    implementation(libs.timber)

    // Firebase
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.crashlytics)
    implementation(libs.firebase.analytics)
    implementation(libs.firebase.auth)

    // Google Sign-In
    implementation(libs.androidx.credentials)
    implementation(libs.androidx.credentials.play.services.auth)
    implementation(libs.googleid)


    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.mockk)
    testImplementation(libs.turbine)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}

val validateReleaseConfiguration = tasks.register("validateReleaseConfiguration") {
    group = "verification"
    description =
        "Validates that all required configuration secrets and release signing credentials are provided for release builds."
    doLast {
        val missingOrInvalidConfigKeys = requiredReleaseKeys.filter { key ->
            isPlaceholderSecret(getSecret(key))
        }
        if (missingOrInvalidConfigKeys.isNotEmpty()) {
            throw GradleException(
                "Release build failed due to missing or placeholder required configuration key(s): " +
                        "${missingOrInvalidConfigKeys.joinToString(", ")}. " +
                        "Please provide valid, non-placeholder values in local.properties or environment variables."
            )
        }

        val storeFilePath = getSecret("RELEASE_STORE_FILE")
        val storePassword = getSecret("RELEASE_STORE_PASSWORD")
        val keyAlias = getSecret("RELEASE_KEY_ALIAS")
        val keyPassword = getSecret("RELEASE_KEY_PASSWORD")

        val missingSigningDetails = mutableListOf<String>()
        if (storeFilePath.isBlank()) {
            missingSigningDetails.add("RELEASE_STORE_FILE is missing")
        } else if (!file(storeFilePath).exists()) {
            missingSigningDetails.add("RELEASE_STORE_FILE file does not exist at: $storeFilePath")
        }
        if (storePassword.isBlank()) missingSigningDetails.add("RELEASE_STORE_PASSWORD is missing")
        if (keyAlias.isBlank()) missingSigningDetails.add("RELEASE_KEY_ALIAS is missing")
        if (keyPassword.isBlank()) missingSigningDetails.add("RELEASE_KEY_PASSWORD is missing")

        if (missingSigningDetails.isNotEmpty()) {
            throw GradleException(
                "Release build failed due to missing or invalid release signing credentials: " +
                        "${missingSigningDetails.joinToString("; ")}. " +
                        "Please configure valid release keystore properties in local.properties or environment variables."
            )
        }
    }
}

tasks.matching { it.name == "preReleaseBuild" || it.name == "generateReleaseBuildConfig" }
    .configureEach {
        dependsOn(validateReleaseConfiguration)
    }

tasks.register<JacocoReport>("jacocoTestReport") {
    dependsOn("testDebugUnitTest")

    reports {
        xml.required.set(true)
        html.required.set(true)
    }

    val fileFilter = listOf(
        "**/R.class",
        "**/R$*.class",
        "**/BuildConfig.*",
        "**/Manifest*.*",
        "**/*Test*.*",
        "android/**/*.*",
        "**/*_Hilt*.*",
        "**/Hilt_*.*",
        "**/*_Factory*.*",
        "**/*_MembersInjector*.*",
        "**/*_Provide*Factory*.*",
        "**/di/**"
    )

    val debugTree = fileTree("${layout.buildDirectory.get()}/tmp/kotlin-classes/debug") {
        exclude(fileFilter)
    }
    val mainSrc = "${project.projectDir}/src/main/java"

    sourceDirectories.setFrom(files(mainSrc))
    classDirectories.setFrom(files(debugTree))
    executionData.setFrom(
        fileTree(layout.buildDirectory.get()) {
            include(
                "outputs/unit_test_code_coverage/debugUnitTest/testDebugUnitTest.ec",
                "jacoco/testDebugUnitTest.exec"
            )
        }
    )
}

tasks.register<JacocoCoverageVerification>("jacocoTestCoverageVerification") {
    dependsOn("jacocoTestReport")

    val fileFilter = listOf(
        "**/R.class",
        "**/R$*.class",
        "**/BuildConfig.*",
        "**/Manifest*.*",
        "**/*Test*.*",
        "android/**/*.*",
        "**/*_Hilt*.*",
        "**/Hilt_*.*",
        "**/*_Factory*.*",
        "**/*_MembersInjector*.*",
        "**/*_Provide*Factory*.*",
        "**/di/**",
        "**/ui/**",
        "**/*Screen*.*",
        "**/*Compose*.*",
        "**/*BottomSheet*.*",
        "**/*Card*.*",
        "**/*Header*.*",
        "**/*Divider*.*",
        "**/*Theme*.*",
        "**/*Color*.*"
    )

    val debugTree = fileTree("${layout.buildDirectory.get()}/tmp/kotlin-classes/debug") {
        exclude(fileFilter)
    }
    val mainSrc = "${project.projectDir}/src/main/java"

    sourceDirectories.setFrom(files(mainSrc))
    classDirectories.setFrom(files(debugTree))
    executionData.setFrom(
        fileTree(layout.buildDirectory.get()) {
            include(
                "outputs/unit_test_code_coverage/debugUnitTest/testDebugUnitTest.ec",
                "jacoco/testDebugUnitTest.exec"
            )
        }
    )

    violationRules {
        rule {
            element = "BUNDLE"
            limit {
                counter = "LINE"
                value = "COVEREDRATIO"
                minimum = "0.90".toBigDecimal()
            }
        }
    }
}
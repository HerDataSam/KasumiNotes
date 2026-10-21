import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
    alias(libs.plugins.android)
    alias(libs.plugins.legacyKapt)
    alias(libs.plugins.ksp)
    alias(libs.plugins.safeArgs)
    alias(libs.plugins.ossLicenses)
}

android {
    compileSdk = 37

    defaultConfig {
        applicationId = "com.github.herdatasam.kasuminotes"
        minSdk = 23
        //targetSdk = 36
        versionCode = 67
        versionName = "1.2.1k"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        getByName("release") {
            isShrinkResources = false
            isMinifyEnabled = false
            proguardFiles(
                //getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        getByName("debug") {
            applicationIdSuffix = ".debug"
            isDebuggable = true
        }
    }

    compileOptions {
        isCoreLibraryDesugaringEnabled = true
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }

    tasks.withType<KotlinCompile>().configureEach {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_21)
        }
    }

    tasks.matching { it.name.contains("OssLicensesCleanUp") }.configureEach {
        mustRunAfter(tasks.matching { it.name.contains("OssDependencyTask") })
    }

    buildFeatures {
        buildConfig = true
        dataBinding = true
        viewBinding = true
    }

    namespace = "com.github.malitsplus.shizurunotes"

    sourceSets {
        getByName("main") {
            res.directories.add("src/main/res/items")
        }
    }
}

dependencies {
    implementation(libs.kspSymbolProcessingApi)
    implementation(fileTree(mapOf("dir" to "libs", "include" to listOf("*.jar"))))
    implementation(libs.appcompat)
    implementation(libs.coreKtx)
    implementation(libs.material)
    implementation(libs.constraintlayout)
    implementation(libs.navigationFragmentKtx)
    implementation(libs.navigationUiKtx)
    implementation(libs.kotlinReflect)

    //implementation(libs.lifecycleExtensions)
    implementation(libs.junit)
    implementation(libs.legacySupportV4)
    implementation(libs.recyclerview)
    implementation(libs.lifecycleViewmodelKtx)
    implementation(libs.lifecycleLivedataKtx)
    androidTestImplementation(libs.testExtJunit)
    androidTestImplementation(libs.espressoCore)

    implementation(files("libs/commons-compress-1.19.jar"))
    implementation(project(":calendarview"))

    ksp(libs.glideCompiler)
    implementation(libs.glide)
    implementation(libs.okhttp)
    implementation(libs.gson)
    implementation(libs.preferenceKtx)
    implementation(libs.guava)
    implementation(libs.viewpager2)

    implementation(libs.processPhoenix)
    implementation(libs.superTextView)
    implementation(libs.materialDialogsCore)
    implementation(libs.materialSearchBar)

    coreLibraryDesugaring(libs.desugarJdkLibs)

    // Some features
    implementation(libs.powerSpinner)

    // Parser
    implementation(libs.jsoup)

    // Room components
    implementation(libs.roomRuntime)
    ksp(libs.roomCompiler)
    implementation(libs.roomKtx)
}

plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeCompiler)
}

android {
    namespace = "com.example.cmpissue"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "com.example.cmpissue"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = 1
        versionName = "1.0.0"
    }

    buildTypes {
        debug {
            isMinifyEnabled = false
        }
        release {
            isMinifyEnabled = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    buildFeatures {
        compose = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }

    packaging {
        resources.excludes += "/META-INF/{AL2.0,LGPL2.1}"
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_21)
    }
}

dependencies {
    // Depend on the shared composeApp module
    implementation(project(":composeApp"))

    // AndroidX
    implementation(libs.androidx.activity.compose)
}

// ╔════════════════════════════════════════════════════════════════════════════╗
// ║ WORKAROUND PART 2/2: Register compose resources from composeApp module     ║
// ║                                                                            ║
// ║ BUG: Assets generated in KMP library module are not automatically merged   ║
// ║      into the application APK when using the new AGP 9.0 KMP plugin.       ║
// ║                                                                            ║
// ║ TO TEST THE BUG: Comment out the code block below (lines 68-87)            ║
// ║ TO APPLY FIX: Uncomment the code block below                               ║
// ║                                                                            ║
// ║ NOTE: Both PART 1 (in composeApp) and PART 2 (here) must be uncommented    ║
// ║       for the workaround to work correctly.                                ║
// ╚════════════════════════════════════════════════════════════════════════════╝

// >>> WORKAROUND START - Uncomment this block to apply the fix <<<
/*
androidComponents {
    onVariants(selector().all()) { variant ->
        // Path to the generated compose resources in composeApp module
        val composeResourcesAssetsDir = rootProject.file(
            "composeApp/build/generated/compose/resourceGenerator/androidMain/assets"
        )
        // Register the compose resources directory as an asset source
        variant.sources.assets?.addStaticSourceDirectory(composeResourcesAssetsDir.absolutePath)
    }
}

// Ensure compose resources are generated before androidApp builds
afterEvaluate {
    val composeResourceTasks = listOf(
        ":composeApp:copyAndroidMainComposeResourcesToAndroidAssets",
        ":composeApp:prepareComposeResourcesTaskForCommonMain",
        ":composeApp:convertXmlValueResourcesForCommonMain",
        ":composeApp:copyNonXmlValueResourcesForCommonMain"
    )

    tasks.matching { task ->
        task.name.contains("merge") && task.name.contains("Assets")
    }.configureEach {
        composeResourceTasks.forEach { taskPath ->
            dependsOn(taskPath)
        }
    }
}
*/
// >>> WORKAROUND END <<<

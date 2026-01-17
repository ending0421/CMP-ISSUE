import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.kotlin.multiplatform.library)
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

/**
 * Compose Multiplatform Resources Configuration
 *
 * This configures the resource generation for the shared UI module.
 * Resources defined in commonMain/composeResources/ will be compiled
 * and made accessible via the generated Res class.
 */
compose {
    resources {
        publicResClass = true
        packageOfResClass = "com.example.cmpissue.resources"
        generateResClass = always
    }
}

kotlin {
    /**
     * Android Library Target Configuration
     *
     * Using the new AGP 9.0.0 KMP library plugin: com.android.kotlin.multiplatform.library
     * This is the recommended approach for KMP modules targeting Android in AGP 9.0+
     */
    androidLibrary {
        namespace = "com.example.cmpissue.ui"
        compileSdk = libs.versions.android.compileSdk.get().toInt()
        minSdk = libs.versions.android.minSdk.get().toInt()

        compilations.all {
            compileTaskProvider.configure {
                compilerOptions.jvmTarget.set(JvmTarget.JVM_21)
            }
        }
    }

    /**
     * iOS Targets (for completeness - the issue is Android-specific)
     */
    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "ComposeApp"
            isStatic = true
        }
    }

    sourceSets {
        commonMain.dependencies {
            // Compose Multiplatform UI
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)

            // Compose Resources - Required for stringResource(), painterResource(), etc.
            implementation(libs.compose.components.resources)

            // Lifecycle
            implementation(libs.androidx.lifecycle.viewmodel)
            implementation(libs.androidx.lifecycle.runtimeCompose)
        }

        androidMain.dependencies {
            implementation(libs.androidx.activity.compose)
        }
    }
}

// ╔════════════════════════════════════════════════════════════════════════════╗
// ║ WORKAROUND PART 1/2: Fix CopyResourcesToAndroidAssetsTask outputDirectory  ║
// ║                                                                            ║
// ║ BUG: The Compose Multiplatform plugin fails to configure 'outputDirectory' ║
// ║      when using com.android.kotlin.multiplatform.library plugin.           ║
// ║                                                                            ║
// ║ TO TEST THE BUG: Comment out the code block below (lines 82-97)            ║
// ║ TO APPLY FIX: Uncomment the code block below                               ║
// ╚════════════════════════════════════════════════════════════════════════════╝

// >>> WORKAROUND START - Uncomment this block to apply the fix <<<
/*
project.afterEvaluate {
    tasks.named("copyAndroidMainComposeResourcesToAndroidAssets").configure {
        val outputDir = project.layout.buildDirectory.dir(
            "generated/compose/resourceGenerator/androidMain/assets"
        )
        // Use reflection to set outputDirectory since the task class is internal
        val method = this::class.java.getMethod("getOutputDirectory")
        val property = method.invoke(this) as org.gradle.api.file.DirectoryProperty
        property.set(outputDir)
    }
}
*/
// >>> WORKAROUND END <<<

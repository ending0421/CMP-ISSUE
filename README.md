# CMP-ISSUE: Compose Multiplatform Resources Missing in APK

## Bug Report

**Issue:** Compose Multiplatform resources are not packaged into the Android APK when using AGP 9.0.0 with the `com.android.kotlin.multiplatform.library` plugin.

## Environment

| Component             | Version |
|-----------------------|---------|
| Kotlin                | 2.3.0   |
| Compose Multiplatform | 1.10.0  |
| Android Gradle Plugin | 9.0.0   |
| Gradle                | 9.2.1   |
| JDK                   | 21      |

## Project Structure

```
CMP-ISSUE/
├── composeApp/                    # KMP Library with Compose UI
│   ├── build.gradle.kts           # Uses com.android.kotlin.multiplatform.library
│   └── src/commonMain/
│       ├── kotlin/.../App.kt      # Composable using stringResource()
│       └── composeResources/
│           └── values/strings.xml # String resources
│
└── androidApp/                    # Android Application
    ├── build.gradle.kts           # Uses com.android.application
    └── src/main/
        └── kotlin/.../MainActivity.kt
```

## How to Test

### To Reproduce the Bug

1. Comment out the workaround code blocks in BOTH files:
   - `composeApp/build.gradle.kts` (lines marked with `WORKAROUND PART 1/2`)
   - `androidApp/build.gradle.kts` (lines marked with `WORKAROUND PART 2/2`)
2. Run: `./gradlew clean :androidApp:assembleDebug`
3. Install and launch: `./gradlew :androidApp:installDebug`
4. **Result:** App crashes with `MissingResourceException`

### To Verify the Fix

1. Uncomment the workaround code blocks in BOTH files
2. Run: `./gradlew clean :androidApp:assembleDebug`
3. Install and launch: `./gradlew :androidApp:installDebug`
4. **Result:** App runs successfully and displays the text

### Verify APK Contents

```bash
# Should show NO composeResources when bug is present
unzip -l androidApp/build/outputs/apk/debug/androidApp-debug.apk | grep composeResources

# Should show the .cvr file when fix is applied
# assets/composeResources/com.example.cmpissue.resources/values/strings.commonMain.cvr
```

## Expected Behavior

The app should display:
- "Hello from Compose Resources!" (headline)
- "This app demonstrates the resource loading issue with AGP 9.0 and CMP 1.10" (body)
- A "Click Me" button

## Actual Behavior

The app crashes immediately on launch with:

```
org.jetbrains.compose.resources.MissingResourceException:
Missing resource with path: composeResources/com.example.cmpissue.resources/values/strings.commonMain.cvr
    at org.jetbrains.compose.resources.DefaultAndroidResourceReader.getResourceAsStream(ResourceReader.android.kt:80)
    at org.jetbrains.compose.resources.StringResourcesUtilsKt$getStringItem$2.invokeSuspend(StringResourcesUtils.kt:26)
    ...
```

## Root Cause Analysis

### 1. The `CopyResourcesToAndroidAssetsTask` is misconfigured

Running the copy task directly reveals the actual bug:

```bash
./gradlew :composeApp:copyAndroidMainComposeResourcesToAndroidAssets --info
```

**Error:**

```
A problem was found with the configuration of task ':composeApp:copyAndroidMainComposeResourcesToAndroidAssets' (type 'CopyResourcesToAndroidAssetsTask').
  - Type 'org.jetbrains.compose.resources.CopyResourcesToAndroidAssetsTask' property 'outputDirectory' doesn't have a configured value.

    Reason: This property isn't marked as optional and no value has been configured.
```

This shows that the Compose Multiplatform Gradle plugin fails to configure the `outputDirectory` property when used with the new `com.android.kotlin.multiplatform.library` plugin.

### 2. Resources are prepared but not copied

Resources ARE generated in the preparation phase:

```
composeApp/build/generated/compose/resourceGenerator/preparedResources/commonMain/composeResources/
└── values/strings.commonMain.cvr
```

But the copy task fails to copy them to the Android assets directory:

```
composeApp/build/generated/compose/resourceGenerator/androidMain/assets/
# (this directory is never created)
```

### 3. APK does not contain compose resources

You can verify the resources are missing from the APK:

```bash
unzip -l androidApp/build/outputs/apk/debug/androidApp-debug.apk | grep composeResources
# (no output - resources are missing)
```

### 4. No Official API to Configure outputDirectory

The `CopyResourcesToAndroidAssetsTask` is an internal class (`org.jetbrains.compose.resources.CopyResourcesToAndroidAssetsTask`). There is **no official public API** to configure its `outputDirectory` property. The workaround requires reflection to access this internal property, which is fragile and may break in future versions.

### Summary

The Compose Multiplatform plugin does not properly integrate with AGP 9.0's new `com.android.kotlin.multiplatform.library` plugin. Specifically:

1. It fails to configure the `outputDirectory` for `CopyResourcesToAndroidAssetsTask`
2. Assets are not registered with the new KMP library plugin's asset publication mechanism
3. There is no official API to fix this - only reflection-based workarounds

## Workaround

The workaround requires changes in **BOTH** modules and **BOTH** must be applied together.

### Part 1: Fix composeApp (Library Module)

In `composeApp/build.gradle.kts`, uncomment the workaround block:

```kotlin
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
```

### Part 2: Register assets in androidApp (Application Module)

In `androidApp/build.gradle.kts`, uncomment the workaround block:

```kotlin
androidComponents {
    onVariants(selector().all()) { variant ->
        val composeResourcesAssetsDir = rootProject.file(
            "composeApp/build/generated/compose/resourceGenerator/androidMain/assets"
        )
        variant.sources.assets?.addStaticSourceDirectory(composeResourcesAssetsDir.absolutePath)
    }
}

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
```

### Why this workaround is problematic

- **Reflection required:** Must use reflection to access internal `CopyResourcesToAndroidAssetsTask` API
- **No official API:** There is no public configuration option for this task
- **Multi-module burden:** Requires configuration in every application module that consumes the library
- **Hardcoded paths:** Uses paths that may change in future plugin versions
- **Violates encapsulation:** Library modules should be self-contained

## Suggested Fix

The Compose Multiplatform Gradle plugin should:

1. **Configure outputDirectory automatically** when detecting `com.android.kotlin.multiplatform.library` plugin
2. **Register assets properly** with the new AGP 9.0 KMP library plugin's asset publication mechanism
3. **Provide public API** if manual configuration is ever needed

## Related Issues

- [CMP-7824: Enabling resources in new AGP plugin](https://youtrack.jetbrains.com/issue/CMP-7824)
- [CMP-6982: Support new AGP plugin](https://youtrack.jetbrains.com/issue/CMP-6982)
- [CMP-9204: Support for AGP 9.0.0](https://youtrack.jetbrains.com/issue/CMP-9204)

## License

This is a minimal reproduction project for bug reporting purposes.

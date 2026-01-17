# Bug Description
Compose Multiplatform resources are not packaged into the Android APK when using
AGP 9.0.0 with the `com.android.kotlin.multiplatform.library` plugin. The app
crashes at runtime with `MissingResourceException` because the generated
`.cvr` assets are never copied into the APK.

Repro repo: git@github.com:ending0421/CMP-ISSUE.git

# Performance Issue Description
N/A (this is not a performance issue).

# Affected Platforms
- Android

# Versions
Compose Multiplatform version*: 1.10.0

Kotlin version*: 2.3.0

OS (name, version, arch): macOS 26.2 (arm64)

Device (model or simulator for iOS issues): N/A

JDK (for desktop issues): 21

Browser (for Web issues): N/A

# Reproduction Steps
1. Clone the repro repo: git@github.com:ending0421/CMP-ISSUE.git
2. Comment out the workaround blocks in:
   - `composeApp/build.gradle.kts` (marked `WORKAROUND PART 1/2`)
   - `androidApp/build.gradle.kts` (marked `WORKAROUND PART 2/2`)
3. Run: `./gradlew clean :androidApp:assembleDebug`
4. Install and launch: `./gradlew :androidApp:installDebug`
5. Observe the crash:
   `org.jetbrains.compose.resources.MissingResourceException: Missing resource with path: composeResources/com.example.cmpissue.resources/values/strings.commonMain.cvr`

Optional confirmation of root cause:
- Run: `./gradlew :composeApp:copyAndroidMainComposeResourcesToAndroidAssets --info`
- Error: `CopyResourcesToAndroidAssetsTask` has no configured `outputDirectory`.

# Expected Behavior
Compose Multiplatform resources should be copied into Android assets and
packaged into the APK; the app should display the strings from
`composeResources` instead of crashing.

# Screenshots/video
N/A

# Sample Code
Repro repository: git@github.com:ending0421/CMP-ISSUE.git

Key locations:
- `composeApp/src/commonMain/composeResources/values/strings.xml`
- `composeApp/src/commonMain/kotlin/.../App.kt` (uses `stringResource()`)

# Profiling Data for Performance Issue
N/A

# Additional Information
- The resources are generated under
  `composeApp/build/generated/compose/resourceGenerator/preparedResources/commonMain/composeResources`,
  but `composeApp/build/generated/compose/resourceGenerator/androidMain/assets` is never created.
- The Android docs section "2. Enabling Android Resources" is about opt-in for
  Android `res` processing via `androidResources.enable = true`. This issue is
  about Compose Multiplatform `composeResources` (generated `.cvr`) not being
  copied to Android assets when using `com.android.kotlin.multiplatform.library`.
- This is not an `androidx.*` API issue; it involves `org.jetbrains.compose.resources`.

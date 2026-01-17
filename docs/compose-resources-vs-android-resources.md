# CMP-ISSUE vs Android KMP "Enabling Android Resources"

## Summary
The project README describes a Compose Multiplatform resource packaging failure
when using AGP 9.0.0 with the `com.android.kotlin.multiplatform.library` plugin.
The Android documentation section "2. Enabling Android Resources" describes an
opt-in switch for Android `res` folder processing in the new KMP Android library
plugin. These are different problems with different resource types, pipelines,
and fixes.

## Problem described in README.md (this repo)
- Resource type: Compose Multiplatform resources under
  `src/commonMain/composeResources`.
- Symptom: APK is missing `.cvr` assets; runtime crash with
  `MissingResourceException`.
- Root cause (per README): `CopyResourcesToAndroidAssetsTask` has no configured
  `outputDirectory`, so generated compose resources are not copied to Android
  assets and not packaged into the APK.
- Workaround: reflection to set `outputDirectory` + manual asset registration
  in the application module.

## Problem described in Android docs ("2. Enabling Android Resources")
- Resource type: Android `res` folders.
- Behavior: resource processing is disabled by default for the new
  `kotlin.androidLibrary` plugin to reduce build overhead.
- Fix: explicitly enable Android resource processing with
  `kotlin { androidLibrary { androidResources { enable = true } } }`, and place
  resources in `src/androidMain/res`.

## Core differences
1. Resource system
   - README: Compose Multiplatform `composeResources` (generated `.cvr`).
   - Docs: Android `res` (values/drawable XML).
2. Pipeline and tasks
   - README: Compose resource generator + copy task to Android assets.
   - Docs: AGP resource processing for `res` folders.
3. Failure mode
   - README: task misconfiguration (no outputDirectory) causes missing assets
     even though resources are generated.
   - Docs: resources are skipped because opt-in is required by design.
4. Configuration fix
   - README: workaround uses reflection and manual asset source registration.
   - Docs: DSL flag `androidResources.enable = true`.

## Conclusion
These are not the same issue. Enabling Android `res` processing does not address
Compose Multiplatform `composeResources` asset copying, so the README problem
remains and still warrants a separate issue report.

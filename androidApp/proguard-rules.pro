# Add project specific ProGuard rules here.
# By default, the flags in this file are appended to flags specified
# in the Android SDK.

# Keep Compose resources
-keep class org.jetbrains.compose.resources.** { *; }
-keepclassmembers class org.jetbrains.compose.resources.** { *; }

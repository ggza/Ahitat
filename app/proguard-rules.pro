# Add project specific ProGuard rules here.
# By default, the flags in this file are appended to flags specified
# in E:\AndroidSDK/tools/proguard/proguard-android.txt
# You can edit the include path and order by changing the proguardFiles
# directive in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# Add any project specific keep options here:

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# 1. CRASH REPORTING
# Keep source file names and line numbers so your crash logs in Play Console are readable.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# 2. ANNOTATIONS & GENERICS
# Essential for libraries like Room, Gson, or Retrofit to work correctly.
-keepattributes *Annotation*
-keepattributes Signature
-keepattributes EnclosingMethod
-keepattributes InnerClasses
-keepattributes Exceptions

# 3. ANDROID COMPONENT SUPPORT
# Keep all custom Views used in XML layouts (so LayoutInflater doesn't crash).
-keep public class * extends android.view.View {
    public <init>(android.content.Context);
    public <init>(android.content.Context, android.util.AttributeSet);
    public <init>(android.content.Context, android.util.AttributeSet, int);
}

# Keep all Activities, Services, etc. from XML (R8 usually does this, but this is a safety net).
-keep public class * extends android.app.Activity
-keep public class * extends android.app.Application
-keep public class * extends android.app.Service
-keep public class * extends android.content.BroadcastReceiver
-keep public class * extends android.content.ContentProvider

# 4. MATERIAL DESIGN & ANDROIDX
# Prevents stripping necessary code for animations and transitions.
-keep class com.google.android.material.** { *; }
-keep class androidx.** { *; }
-dontwarn com.google.android.material.**
-dontwarn androidx.**

# 5. ENUMS
# Keep standard enum methods (values and valueOf) needed for reflection.
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
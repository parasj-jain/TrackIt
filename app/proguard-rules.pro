# TrackIt ProGuard / R8 Rules

# --------------------------------------------------------------------------------
# General / Optimization & Debugging Attributes
# Preserve line numbers and source file attributes for readable stack traces
# --------------------------------------------------------------------------------
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# --------------------------------------------------------------------------------
# Gson & Network Data Models
# Preserve data model fields used during Gson JSON serialization/deserialization
# --------------------------------------------------------------------------------
-keepattributes RuntimeVisibleAnnotations,RuntimeVisibleParameterAnnotations
-dontwarn sun.misc.Unsafe
-keepclassmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
}

# Keep network request, response, and data model classes
-keep class com.paras.trackit.core.network.models.** { *; }
-keep class com.paras.trackit.data.models.** { *; }
-keep class com.paras.trackit.core.models.** { *; }

# --------------------------------------------------------------------------------
# Retrofit & OkHttp
# --------------------------------------------------------------------------------
-keepclassmembers,allowobfuscation interface * {
    @retrofit2.http.* <methods>;
}
-dontwarn retrofit2.**
-keep class com.paras.trackit.core.network.ApiEndPoint { *; }

-dontwarn okhttp3.**
-dontwarn okio.**
-keepnames class okhttp3.internal.publicsuffix.PublicSuffixDatabase

# --------------------------------------------------------------------------------
# Hilt / Dependency Injection
# --------------------------------------------------------------------------------
-keep class * extends dagger.hilt.internal.UnsafeCasts
-keepclassmembers class * {
    @javax.inject.Inject <init>(...);
    @jakarta.inject.Inject <init>(...);
}

# --------------------------------------------------------------------------------
# UI & Library Dontwarn Rules
# --------------------------------------------------------------------------------
-dontwarn coil.**
-dontwarn com.iranyans.composecharts.**
-dontwarn androidx.security.crypto.**

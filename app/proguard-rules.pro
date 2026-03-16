# ============================================================
# HangTimer ProGuard / R8 Rules
# ============================================================

# ---- 난독화 강화 ----
-optimizationpasses 5
-allowaccessmodification
-repackageclasses ''
-flattenpackagehierarchy ''
-overloadaggressively

# 소스 파일명, 라인 정보 제거 (디컴파일 시 원본 추적 불가)
-renamesourcefileattribute ''
-keepattributes SourceFile,LineNumberTable

# ---- Room DB ----
-keep class com.hangtimer.data.model.** { *; }
-keep class com.hangtimer.data.db.** { *; }

# ---- Kotlin ----
-dontwarn kotlin.**
-keep class kotlin.Metadata { *; }
-keepclassmembers class **$WhenMappings { <fields>; }

# ---- Compose ----
-dontwarn androidx.compose.**

# ---- Coroutines ----
-dontwarn kotlinx.coroutines.**

# ---- R8 full mode compatibility ----
-keepclassmembers,allowobfuscation class * {
    @com.google.gson.annotations.SerializedName <fields>;
}

# Enum 보존 (GripType 등 Room TypeConverter에서 사용)
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# ---- Android 기본 ----
-keep public class * extends android.app.Application
-keep public class * extends android.app.Activity
-keep public class * extends android.app.Service

# ---- TTS ----
-keep class android.speech.tts.** { *; }

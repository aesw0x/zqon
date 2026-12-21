# zqon R8 / ProGuard rules

# Keep WorkManager workers instantiated by reflection
-keep class com.aeswox.zqon.sensors.StepSnapshotWorker { *; }
-keep class * extends androidx.work.ListenableWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}

# Keep Health Connect client records and platform interop
-keep class androidx.health.connect.** { *; }
-dontwarn androidx.health.connect.**

# Keep Google Play Services Code Scanner / ML Kit barcode models
-keep class com.google.mlkit.vision.codescanner.** { *; }
-keep class com.google.mlkit.vision.barcode.** { *; }
-dontwarn com.google.mlkit.**

# Preserve Compose metadata and line numbers for readable crash reports
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

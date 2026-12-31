# zqon R8 / ProGuard rules

# Keep WorkManager workers instantiated by reflection
-keep class com.aeswox.zqon.sensors.StepSnapshotWorker { *; }
-keep class * extends androidx.work.ListenableWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}

# Keep Room databases (including WorkManager's internal WorkDatabase_Impl) and App Startup initializers
-keep class * extends androidx.room.RoomDatabase { <init>(); }
-keep class androidx.work.impl.WorkDatabase_Impl { *; }
-keep class * extends androidx.work.Worker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}
-keep class * extends androidx.work.InputMerger { <init>(); }
-keep class * extends androidx.startup.Initializer { <init>(); }

# Keep Health Connect client records and platform interop
-keep class androidx.health.connect.** { *; }
-dontwarn androidx.health.connect.**

# Keep Google Play Services Code Scanner / ML Kit barcode models
-keep class com.google.mlkit.vision.codescanner.** { *; }
-keep class com.google.mlkit.vision.barcode.** { *; }
-dontwarn com.google.mlkit.**

# Keep Google Filament native JNI bindings
-keep class com.google.android.filament.** { *; }
-dontwarn com.google.android.filament.**

# Preserve Compose metadata and line numbers for readable crash reports
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

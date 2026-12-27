# Keep CrackGauge serialization models
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod
-keepclassmembers class com.northfield.crackgauge.domain.** { *; }
-keep class com.northfield.crackgauge.domain.**$Companion { *; }
-keep @kotlinx.serialization.Serializable class com.northfield.crackgauge.** { *; }
-keepclassmembers class * {
    @kotlinx.serialization.SerialName <fields>;
}

# Room entities and database
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class com.northfield.crackgauge.** { *; }
-dontwarn androidx.room.paging.**

# Google Play Billing Library v8
-keep class com.android.billingclient.api.** { *; }
-dontwarn com.android.billingclient.**

# Firebase AI Logic, Auth & Firestore
-keep class com.google.firebase.ai.** { *; }
-keep class com.google.firebase.auth.** { *; }
-keep class com.google.firebase.firestore.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }

# CameraX & Glance
-keep class androidx.camera.** { *; }
-keep class androidx.glance.** { *; }

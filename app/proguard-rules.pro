# ClauseCraft R8 Full-Mode Keep Rules

# Kotlinx Serialization
-keepattributes *Annotation*,InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.northfield.clausecraft.**$$serializer { *; }
-keepclassmembers class com.northfield.clausecraft.** {
    *** Companion;
}
-keepclasseswithmembers class com.northfield.clausecraft.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Room Database
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**

# Google Play Billing v8
-keep class com.android.billingclient.** { *; }

# AndroidX Credentials & Google ID
-keep class androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }
-dontwarn androidx.credentials.**

# Firebase AI / Auth / Firestore
-keepattributes Signature
-keepclassmembers class com.google.firebase.** { *; }
-dontwarn com.google.firebase.**

# Glance AppWidget
-keep class com.northfield.clausecraft.widget.** { *; }

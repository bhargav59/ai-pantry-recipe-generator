# Add project specific ProGuard rules here.
-keepattributes Signature
-keepattributes *Annotation*

# Gson
-keepattributes SerializedName
-keep class com.pantrypal.app.data.model.** { *; }

# Room
-keep class * extends androidx.room.RoomDatabase

# ML Kit
-keep class com.google.mlkit.** { *; }

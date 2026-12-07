-keepattributes *Annotation*, Signature, InnerClasses, EnclosingMethod

# kotlinx.serialization
-keep,includedescriptorclasses class com.app.sakinah.core.model.**$$serializer { *; }
-keepclassmembers class com.app.sakinah.core.model.** {
    *** Companion;
}
-keepclasseswithmembers class com.app.sakinah.core.model.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Room & Media3
-keep class androidx.room.** { *; }
-keep class androidx.media3.** { *; }
-dontwarn okhttp3.**
-dontwarn okio.**

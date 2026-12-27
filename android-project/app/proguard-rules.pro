# AI Buddy / Fluelo ProGuard & R8 Rules (v1.0.0)

-keepattributes *Annotation*, Signature, InnerClasses, EnclosingMethod, SourceFile, LineNumberTable

# Keep KotlinX Serialization classes, companion serializers, and fields
-keepattributes RuntimeVisibleAnnotations, AnnotationDefault
-dontwarn kotlinx.serialization.**
-keep,includedescriptorclasses class com.aibuddy.**$$serializer { *; }
-keepclassmembers class com.aibuddy.** {
    *** Companion;
}
-keepclasseswithmembers class com.aibuddy.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keepclassmembers class * {
    @kotlinx.serialization.Serializable <fields>;
}
-keep class * implements kotlinx.serialization.KSerializer {
    <init>(...);
}

# Keep all Fluelo Live protocol, data models, domain models, and preferences
-keep class com.aibuddy.live.** { *; }
-keep class com.aibuddy.data.chat.** { *; }
-keep class com.aibuddy.data.tutor.** { *; }
-keep class com.aibuddy.data.mode.** { *; }
-keep class com.aibuddy.data.learn.** { *; }
-keep class com.aibuddy.data.app.** { *; }
-keep class com.aibuddy.data.security.** { *; }
-keep class com.aibuddy.data.preferences.** { *; }
-keep class com.aibuddy.data.flashcard.model.** { *; }
-keep class com.aibuddy.data.history.model.** { *; }
-keep class com.aibuddy.domain.** { *; }

# Keep Room Database DAOs and Entities
-keep class * extends androidx.room.RoomDatabase
-keep class com.aibuddy.data.db.** { *; }
-keep class com.aibuddy.data.history.dao.** { *; }
-keep class com.aibuddy.data.flashcard.dao.** { *; }
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao interface * { *; }

# OkHttp WebSocket, Okio & Conscrypt
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn javax.annotation.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**
-keep class okhttp3.** { *; }
-keep interface okhttp3.** { *; }

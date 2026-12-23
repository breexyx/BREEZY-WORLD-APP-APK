# ProGuard / R8 rules for Breezy World

# Preserve Firestore data model classes and their annotations if minification is enabled
-keep class com.example.data.** { *; }
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod,SourceFile,LineNumberTable

# Preserve Google Play Services & Credential Manager classes reflected at runtime
-keep class com.google.firebase.firestore.DocumentId
-keep class com.google.firebase.firestore.ServerTimestamp
-keep class com.google.firebase.firestore.IgnoreExtraProperties
-keep class androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }

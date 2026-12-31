# Seedopy - For Toddlers R8 / ProGuard rules

# Preserve readable line numbers and metadata for Google Play Console crash reports
-keepattributes SourceFile,LineNumberTable,*Annotation*,Signature,InnerClasses,EnclosingMethod
-renamesourcefileattribute SourceFile

# Keep Kotlin metadata used by Compose and coroutines
-keep class kotlin.Metadata { *; }

# Keep Credential Manager & Google ID token option classes accessed reflectively
-keep class androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }

# Keep Firebase Auth models & GoogleAuthProvider reflective lookups
-dontwarn com.google.android.gms.**
-dontwarn org.apache.http.**
-keepclassmembers class * extends com.google.firebase.auth.FirebaseUser { *; }

# Silence harmless optional annotations pulled transitively by Google Play Services
-dontwarn javax.annotation.**
-dontwarn org.checkerframework.**
-dontwarn com.google.errorprone.annotations.**

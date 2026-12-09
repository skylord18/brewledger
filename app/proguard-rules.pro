# Keep generic signatures & annotations for Gson & Room reflection
-keepattributes Signature
-keepattributes *Annotation*
-keepattributes InnerClasses,EnclosingMethod

# Keep all Room entities, TypeConverter models, and JSON backup DTOs
-keep class com.brewledger.app.data.local.entity.** { *; }
-keep class com.brewledger.app.data.sync.** { *; }
-keep class com.brewledger.app.domain.CoffeeBeanBackupDto { *; }
-keep class com.brewledger.app.domain.BrewLogBackupDto { *; }
-keep class com.brewledger.app.domain.BrewLedgerBackup { *; }
-keep class com.brewledger.app.domain.BackupSummary { *; }

# Keep Gson TypeToken subclasses
-keep class com.google.gson.reflect.TypeToken { *; }
-keep class * extends com.google.gson.reflect.TypeToken

# Keep Room database & generated implementations
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**

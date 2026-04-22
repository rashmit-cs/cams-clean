plugins {
    id("com.android.application") version "8.1.2" apply false
    id("org.jetbrains.kotlin.android") version "1.9.22" apply false

    // ✅ Serialization plugin
    id("org.jetbrains.kotlin.plugin.serialization") version "1.9.22" apply false

    // ✅ ADD THIS ALSO (you missed this earlier)
    id("com.google.gms.google-services") version "4.4.1" apply false
}
plugins {
    // Use either the alias OR the id, but not both
    alias(libs.plugins.android.application) apply false
    id("org.jetbrains.kotlin.android") version "1.9.23" apply false
    id("com.google.gms.google-services") version "4.4.0" apply false
}

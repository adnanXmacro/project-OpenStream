// Starting versions. Bump to the latest compatible set if the build asks
// (check the Chaquopy docs for which AGP/Gradle versions it supports).
plugins {
    id("com.android.application") version "8.5.2" apply false
    id("org.jetbrains.kotlin.android") version "1.9.24" apply false
    id("com.chaquo.python") version "16.0.0" apply false
}

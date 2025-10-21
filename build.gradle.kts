plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.hilt) apply false // Ajout du plugin Hilt au niveau du projet
    id("com.google.devtools.ksp") version "2.0.21-1.0.26" apply false
}

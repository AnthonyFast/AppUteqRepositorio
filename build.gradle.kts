// Archivo de build de nivel superior.
plugins {
    alias(libs.plugins.android.application) apply false
    // Fija la versión de Kotlin (AGP 9 trae Kotlin integrado; esto lo actualiza a la requerida por supabase-kt).
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.serialization) apply false
}

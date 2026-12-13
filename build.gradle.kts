// Archivo de build raíz. Aquí solo se declaran los plugins que usa el módulo :app.
// Las versiones están fijadas aquí para que todo el proyecto use la misma versión.
plugins {
    id("com.android.application") version "8.5.2" apply false
    id("org.jetbrains.kotlin.android") version "2.0.21" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.21" apply false
    id("com.google.devtools.ksp") version "2.0.21-1.0.25" apply false
}

plugins {
    id("com.google.devtools.ksp")
    id("com.google.dagger.hilt.android")
}
dependencies {
    add("implementation", "com.google.dagger:hilt-android:2.60.1")
    add("ksp", "com.google.dagger:hilt-compiler:2.60.1")
}

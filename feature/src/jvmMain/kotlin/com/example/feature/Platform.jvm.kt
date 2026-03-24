package com.example.feature
/**
 * Android/JVM реализация
 */
actual fun getCurrentTimeMillis(): Long {
    return System.currentTimeMillis()
}

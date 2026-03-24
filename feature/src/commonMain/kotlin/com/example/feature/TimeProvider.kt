package com.example.feature

interface TimeProvider {
    fun now(): Long
}

class SystemTimeProvider : TimeProvider {
    override fun now(): Long = getCurrentTimeMillis()
}

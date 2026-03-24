package com.example.feature

class FakeTimeProvider : TimeProvider {
    var currentTime = 0L
    override fun now(): Long = currentTime

    fun advanceTimeBy(millis: Long) {
        currentTime += millis
    }
}

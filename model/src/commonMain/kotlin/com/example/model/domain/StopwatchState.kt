package com.example.model.domain

/**
 * MVVM: Model слой
 * Sealed class для состояний секундомера
 */
sealed class StopwatchState {
    data class Idle(val elapsedMs: Long = 0L) : StopwatchState()

    data class Running(
        val elapsedMs: Long,
        val startTime: Long
    ) : StopwatchState()

    data class Paused(val elapsedMs: Long) : StopwatchState()
}

sealed class StopwatchEvent {
    data class LapRecorded(val lapTime: LapTime) : StopwatchEvent()
    data object Reset : StopwatchEvent()
}

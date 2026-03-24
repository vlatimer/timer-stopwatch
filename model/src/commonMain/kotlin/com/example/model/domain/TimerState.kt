package com.example.model.domain
/**
 * MVVM: Model слой
 * Sealed class для состояний таймера обратного отсчета
 */
sealed class TimerState {
    /**
     * Состояние ожидания — таймер не запущен, время установлено
     * @param totalSeconds установленное время в секундах
     * @param remainingSeconds оставшееся время в секундах
     */
    data class Idle(
        val totalSeconds: Int = 0,
        val remainingSeconds: Int = 0
    ) : TimerState()

    /**
     * Состояние активного отсчета
     */
    data class Running(
        val totalSeconds: Int,
        val remainingSeconds: Int
    ) : TimerState()

    /**
     * Состояние паузы
     */
    data class Paused(
        val totalSeconds: Int,
        val remainingSeconds: Int
    ) : TimerState()

    /**
     * Состояние завершения — таймер достиг нуля
     */
    data object Finished : TimerState()
}

/**
 * События таймера для одноразовых уведомлений
 */
sealed class TimerEvent {
    data object TimerFinished : TimerEvent()
    data class Error(val message: String) : TimerEvent()
}

package com.example.feature.domain

/**
 * MVVM: Model слой (UseCase)
 * UseCase для форматирования времени в различные форматы
 *
 * Single Responsibility: только форматирование времени
 */
class FormatTimeUseCase {

    /**
     * Форматирует секунды в формат MM:SS
     * Используется для таймера
     *
     * @param totalSeconds общее количество секунд
     * @return строка в формате "MM:SS" (например, "05:23")
     */
    fun formatTimerTime(totalSeconds: Int): String {
        val hours = totalSeconds / 3600
        val minutes = totalSeconds % 3600 / 60
        val seconds = totalSeconds % 3600 % 60
        return buildString {
            append(hours.toString().padStart(2, '0'))
            append(':')
            append(minutes.toString().padStart(2, '0'))
            append(':')
            append(seconds.toString().padStart(2, '0'))

        }
    }

    /**
     * Форматирует миллисекунды в формат MM:SS:SS (минуты:секунды:сотые)
     * Используется для секундомера
     *
     * @param elapsedMs прошедшее время в миллисекундах
     * @return строка в формате "MM:SS:SS" (например, "01:23:45" = 1 минута 23 секунды 45 сотых)
     */
    fun formatStopwatchTime(elapsedMs: Long): String {
        val totalSeconds = elapsedMs / 1000
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        val centiseconds = (elapsedMs % 1000) / 10  // сотые доли секунды

        return buildString {
            append(minutes.toString().padStart(2, '0'))
            append(':')
            append(seconds.toString().padStart(2, '0'))
            append(':')
            append(centiseconds.toString().padStart(2, '0'))
        }
    }

    /**
     * Форматирует миллисекунды для отображения круга (лапа)
     *
     * @param lapMs время круга в миллисекундах
     * @return строка в формате "MM:SS:SS"
     */
    fun formatLapTime(lapMs: Long): String {
        return formatStopwatchTime(lapMs)
    }

    /**
     * Форматирует оставшееся время для прогресс-индикатора
     * Возвращает прогресс от 0.0 до 1.0
     *
     * @param remainingSeconds оставшееся время
     * @param totalSeconds общее время
     * @return прогресс (0.0 = 0%, 1.0 = 100%)
     */
    fun calculateProgress(remainingSeconds: Int, totalSeconds: Int): Float {
        if (totalSeconds <= 0) return 0f
        return remainingSeconds.toFloat() / totalSeconds.toFloat()
    }
}

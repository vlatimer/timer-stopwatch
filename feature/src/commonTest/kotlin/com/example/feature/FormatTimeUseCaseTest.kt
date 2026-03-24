package com.example.feature

import com.example.feature.domain.FormatTimeUseCase
import kotlin.test.Test
import kotlin.test.assertEquals

class FormatTimeUseCaseTest {

    private val formatTimeUseCase = FormatTimeUseCase()

    @Test
    fun shouldFormatTimerTimeCorrectly() {
        // 1 минута 30 секунд = 90 секунд → "00:01:30"
        val result = formatTimeUseCase.formatTimerTime(90)
        assertEquals("00:01:30", result)
    }

    @Test
    fun shouldFormatTimerTimeWithZeroSeconds() {
        // 0 секунд → "00:00:00"
        val result = formatTimeUseCase.formatTimerTime(0)
        assertEquals("00:00:00", result)
    }

    @Test
    fun shouldFormatTimerTimeWithHours() {
        // 1 час = 3600 секунд → "01:00:00"
        val result = formatTimeUseCase.formatTimerTime(3600)
        assertEquals("01:00:00", result)
    }

    @Test
    fun shouldFormatTimerTimeWithMinutesAndSeconds() {
        // 2 минуты 30 секунд = 150 секунд → "00:02:30"
        val result = formatTimeUseCase.formatTimerTime(150)
        assertEquals("00:02:30", result)
    }

    @Test
    fun shouldFormatStopwatchTimeCorrectly() {
        // 1 минута 30 секунд 500 миллисекунд → "01:30:50"
        val result = formatTimeUseCase.formatStopwatchTime(90500) // 90.5 секунды
        assertEquals("01:30:50", result)
    }

    @Test
    fun shouldFormatStopwatchTimeWithMilliseconds() {
        // 12.345 секунды → "00:12:34"
        val result = formatTimeUseCase.formatStopwatchTime(12345)
        assertEquals("00:12:34", result)
    }

    @Test
    fun shouldFormatStopwatchTimeWithHours() {
        // 1 час 2 минуты 3 секунды 45 сотых
        val result = formatTimeUseCase.formatStopwatchTime(3723450) // 1 час 2 минуты 3.45 секунды
        assertEquals("62:03:45", result) // 62 минуты = 1 час 2 минуты
    }

    @Test
    fun shouldCalculateProgressCorrectly() {
        // Осталось 30 секунд из 60 → 0.5
        val progress = formatTimeUseCase.calculateProgress(30, 60)
        assertEquals(0.5f, progress)
    }

    @Test
    fun shouldCalculateProgressWithZeroTotal() {
        val progress = formatTimeUseCase.calculateProgress(10, 0)
        assertEquals(0f, progress)
    }

    @Test
    fun shouldCalculateProgressWithZeroRemaining() {
        val progress = formatTimeUseCase.calculateProgress(0, 60)
        assertEquals(0f, progress)
    }

    @Test
    fun shouldFormatLapTimeSameAsStopwatchTime() {
        val lapMs = 90500L
        val lapFormatted = formatTimeUseCase.formatLapTime(lapMs)
        val stopwatchFormatted = formatTimeUseCase.formatStopwatchTime(lapMs)
        assertEquals(stopwatchFormatted, lapFormatted)
    }
}

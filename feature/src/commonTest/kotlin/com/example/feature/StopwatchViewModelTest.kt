package com.example.feature

import com.example.feature.domain.FormatTimeUseCase
import com.example.model.domain.StopwatchState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class StopwatchViewModelTest {

    private lateinit var testDispatcher: TestDispatcher
    private lateinit var formatTimeUseCase: FormatTimeUseCase
    private lateinit var fakeTime: FakeTimeProvider

    @BeforeTest
    fun setup() {
        testDispatcher = StandardTestDispatcher()
        Dispatchers.setMain(testDispatcher)

        formatTimeUseCase = FormatTimeUseCase()
        fakeTime = FakeTimeProvider()
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun shouldStartAndIncrementStopwatch() = runTest {
        val viewModel = StopwatchViewModel(
            formatTimeUseCase,
            fakeTime,
            backgroundScope
        )

        viewModel.start()
        runCurrent()

        fakeTime.currentTime += 1500
        advanceTimeBy(16)
        runCurrent()

        val state = viewModel.state.value
        assertTrue(state is StopwatchState.Running)
        assertTrue(state.elapsedMs >= 1500)
    }

    @Test
    fun shouldPauseAndResumeStopwatch() = runTest {
        val viewModel = StopwatchViewModel(
            formatTimeUseCase,
            fakeTime,
            backgroundScope
        )

        viewModel.start()
        runCurrent()

        fakeTime.currentTime += 1000
        advanceTimeBy(16)
        runCurrent()

        viewModel.pause()
        runCurrent()

        val pausedState = viewModel.state.value as StopwatchState.Paused
        val pausedTime = pausedState.elapsedMs

        // время не должно идти
        fakeTime.currentTime += 1000
        advanceTimeBy(1000)
        runCurrent()

        val stillPaused = viewModel.state.value as StopwatchState.Paused
        assertEquals(pausedTime, stillPaused.elapsedMs)

        // продолжаем
        viewModel.start()
        runCurrent()

        fakeTime.currentTime += 1000
        advanceTimeBy(16)
        runCurrent()

        val runningState = viewModel.state.value as StopwatchState.Running
        assertTrue(runningState.elapsedMs > pausedTime)
    }

    @Test
    fun shouldRecordLapTimes() = runTest {
        val viewModel = StopwatchViewModel(
            formatTimeUseCase,
            fakeTime,
            backgroundScope
        )

        viewModel.start()
        runCurrent()

        fakeTime.currentTime += 1000
        advanceTimeBy(16)
        runCurrent()

        viewModel.recordLap()

        var laps = viewModel.laps.value
        assertEquals(1, laps.size)
        assertEquals(1, laps[0].lapNumber)
        assertTrue(laps[0].timeMs >= 1000)

        fakeTime.currentTime += 2000
        advanceTimeBy(16)
        runCurrent()

        viewModel.recordLap()

        laps = viewModel.laps.value
        assertEquals(2, laps.size)
        assertEquals(2, laps[1].lapNumber)
        assertTrue(laps[1].timeMs >= 2000)
    }

    @Test
    fun shouldResetStopwatch() = runTest {
        val viewModel = StopwatchViewModel(
            formatTimeUseCase,
            fakeTime,
            backgroundScope
        )

        viewModel.start()
        runCurrent()

        fakeTime.currentTime += 1000
        advanceTimeBy(16)
        runCurrent()

        viewModel.recordLap()
        viewModel.reset()
        runCurrent()

        val state = viewModel.state.value
        assertTrue(state is StopwatchState.Idle)
        assertEquals(0L, state.elapsedMs)

        val laps = viewModel.laps.value
        assertTrue(laps.isEmpty())
    }

    @Test
    fun shouldNotRecordLapWhenPaused() = runTest {
        val viewModel = StopwatchViewModel(
            formatTimeUseCase,
            fakeTime,
            backgroundScope
        )

        viewModel.start()
        runCurrent()

        fakeTime.currentTime += 1000
        advanceTimeBy(16)
        runCurrent()

        viewModel.pause()
        runCurrent()

        viewModel.recordLap()

        val laps = viewModel.laps.value
        assertTrue(laps.isEmpty())
    }
}

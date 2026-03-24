package com.example.feature

import com.example.feature.domain.FormatTimeUseCase
import com.example.model.domain.TimerEvent
import com.example.model.domain.TimerState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.test.resetMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class TimerViewModelTest {

    private lateinit var testDispatcher: TestDispatcher
    private lateinit var formatTimeUseCase: FormatTimeUseCase

    @BeforeTest
    fun setup() {
        testDispatcher = StandardTestDispatcher()
        Dispatchers.setMain(testDispatcher)
        formatTimeUseCase = FormatTimeUseCase()
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun shouldCountdownFromSetTime() = runTest(testDispatcher) {
        val viewModel = TimerViewModel(
            formatTimeUseCase = formatTimeUseCase,
            dispatcher = testDispatcher,
            tickDelay = 1
        )

        viewModel.setTime(5)
        viewModel.start()

        advanceUntilIdle()
        advanceTimeBy(5)  // 5 * 1мс = 5 секунд
        advanceUntilIdle()

        assertTrue(viewModel.state.value is TimerState.Finished)
    }
    @Test
    fun shouldEmitFinishEventWhenTimerReachesZero() = runTest(testDispatcher) {
        val viewModel = TimerViewModel(
            formatTimeUseCase = formatTimeUseCase,
            dispatcher = testDispatcher,
            tickDelay = 1
        )

        viewModel.setTime(2)

        var finishEventReceived = false

        val job = launch(testDispatcher) {
            viewModel.events.collect { event ->
                if (event is TimerEvent.TimerFinished) {
                    finishEventReceived = true
                }
            }
        }

        advanceUntilIdle()

        viewModel.start()
        advanceUntilIdle()
        advanceTimeBy(2)  // 2 секунды
        advanceUntilIdle()

        assertTrue(finishEventReceived)
        job.cancel()
    }

    @Test
    fun shouldResetTimerFromFinishedToZero() = runTest(testDispatcher) {
        val viewModel = TimerViewModel(
            formatTimeUseCase = formatTimeUseCase,
            dispatcher = testDispatcher,
            tickDelay = 1
        )

        viewModel.setTime(2)
        viewModel.start()

        advanceUntilIdle()
        advanceTimeBy(2)  // 2 секунды
        advanceUntilIdle()

        assertTrue(viewModel.state.value is TimerState.Finished)

        viewModel.reset()
        advanceUntilIdle()

        val state = viewModel.state.value
        assertTrue(state is TimerState.Idle)
        assertEquals(0, state.remainingSeconds)
    }
}

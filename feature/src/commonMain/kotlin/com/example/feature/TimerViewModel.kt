package com.example.feature

import com.example.feature.domain.FormatTimeUseCase
import com.example.model.domain.TimerEvent
import com.example.model.domain.TimerState
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * MVVM: ViewModel слой
 * Управляет состоянием таймера и бизнес-логикой обратного отсчета
 */
class TimerViewModel(
    private val formatTimeUseCase: FormatTimeUseCase = FormatTimeUseCase(),
    dispatcher: CoroutineDispatcher = Dispatchers.Main,
    private val tickDelay: Long = 1000L
) {
    private val viewModelScope = CoroutineScope(SupervisorJob() + dispatcher)

    private val _state = MutableStateFlow<TimerState>(TimerState.Idle())
    val state: StateFlow<TimerState> = _state.asStateFlow()

    private val _events = MutableSharedFlow<TimerEvent>()
    val events: SharedFlow<TimerEvent> = _events.asSharedFlow()

    private var timerJob: Job? = null

    fun setTime(seconds: Int) {
        val currentState = _state.value
        when (currentState) {
            is TimerState.Idle, is TimerState.Finished -> {
                _state.update {
                    TimerState.Idle(
                        totalSeconds = seconds,
                        remainingSeconds = seconds
                    )
                }
            }
            else -> { }
        }
    }

    fun start() {
        val currentState = _state.value
        when (currentState) {
            is TimerState.Idle -> {
                if (currentState.remainingSeconds > 0) {
                    startCountdown(currentState.remainingSeconds, currentState.totalSeconds)
                }
            }
            is TimerState.Paused -> {
                startCountdown(currentState.remainingSeconds, currentState.totalSeconds)
            }
            else -> { }
        }
    }

    fun pause() {
        timerJob?.cancel()
        timerJob = null
        val currentState = _state.value
        if (currentState is TimerState.Running) {
            _state.update {
                TimerState.Paused(
                    totalSeconds = currentState.totalSeconds,
                    remainingSeconds = currentState.remainingSeconds
                )
            }
        }
    }

    fun reset() {
        timerJob?.cancel()
        timerJob = null
        val currentState = _state.value
        val totalSeconds = when (currentState) {
            is TimerState.Idle -> currentState.totalSeconds
            is TimerState.Running -> currentState.totalSeconds
            is TimerState.Paused -> currentState.totalSeconds
            is TimerState.Finished -> 0
        }
        _state.update {
            TimerState.Idle(
                totalSeconds = totalSeconds,
                remainingSeconds = totalSeconds
            )
        }
    }

    private fun startCountdown(initialRemaining: Int, totalSeconds: Int) {
        timerJob?.cancel()

        _state.update {
            TimerState.Running(
                totalSeconds = totalSeconds,
                remainingSeconds = initialRemaining
            )
        }

        timerJob = viewModelScope.launch {
            var remaining = initialRemaining
            while (remaining > 0) {
                delay(tickDelay)  // 👈 используем tickDelay
                remaining--
                _state.update { currentState ->
                    if (currentState is TimerState.Running) {
                        TimerState.Running(
                            totalSeconds = currentState.totalSeconds,
                            remainingSeconds = remaining
                        )
                    } else {
                        return@launch
                    }
                }
            }
            _state.update { TimerState.Finished }
            _events.emit(TimerEvent.TimerFinished)
            timerJob = null
        }
    }

    fun getFormattedTime(): String {
        val currentState = _state.value
        val seconds = when (currentState) {
            is TimerState.Idle -> currentState.remainingSeconds
            is TimerState.Running -> currentState.remainingSeconds
            is TimerState.Paused -> currentState.remainingSeconds
            is TimerState.Finished -> 0
        }
        return formatTimeUseCase.formatTimerTime(seconds)
    }

    fun getProgress(): Float {
        val currentState = _state.value
        return when (currentState) {
            is TimerState.Idle -> formatTimeUseCase.calculateProgress(
                currentState.remainingSeconds,
                currentState.totalSeconds
            )
            is TimerState.Running -> formatTimeUseCase.calculateProgress(
                currentState.remainingSeconds,
                currentState.totalSeconds
            )
            is TimerState.Paused -> formatTimeUseCase.calculateProgress(
                currentState.remainingSeconds,
                currentState.totalSeconds
            )
            is TimerState.Finished -> 0f
        }
    }

    fun onCleared() {
        timerJob?.cancel()
        timerJob = null
    }
}

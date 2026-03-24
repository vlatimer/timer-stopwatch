package com.example.feature

import com.example.feature.domain.FormatTimeUseCase
import com.example.model.domain.LapTime
import com.example.model.domain.StopwatchEvent
import com.example.model.domain.StopwatchState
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
 * Управляет состоянием секундомера и бизнес-логикой прямого отсчета
 *
 * Точность: до миллисекунды (обновление каждые 16ms ~ 60 FPS)
 */
class StopwatchViewModel(
    private val formatTimeUseCase: FormatTimeUseCase = FormatTimeUseCase(),
    private val timeProvider: TimeProvider = SystemTimeProvider(),
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
) {

    // Состояние секундомера
    private val _state = MutableStateFlow<StopwatchState>(StopwatchState.Idle())
    val state: StateFlow<StopwatchState> = _state.asStateFlow()

    // События
    private val _events = MutableSharedFlow<StopwatchEvent>()
    val events: SharedFlow<StopwatchEvent> = _events.asSharedFlow()

    // Список кругов (лапов)
    private val _laps = MutableStateFlow<List<LapTime>>(emptyList())
    val laps: StateFlow<List<LapTime>> = _laps.asStateFlow()

    private var stopwatchJob: Job? = null
    private var lastLapTime: Long = 0L  // Время последнего круга для расчета разницы

    /**
     * Запустить секундомер
     */
    fun start() {
        val currentState = _state.value
        when (currentState) {
            is StopwatchState.Idle -> {
                startTimer(currentState.elapsedMs)
            }
            is StopwatchState.Paused -> {
                startTimer(currentState.elapsedMs)
            }
            else -> {
                // Уже запущен — ничего не делаем
            }
        }
    }

    /**
     * Поставить на паузу
     */
    fun pause() {
        stopwatchJob?.cancel()
        stopwatchJob = null

        val currentState = _state.value
        if (currentState is StopwatchState.Running) {
            _state.update {
                StopwatchState.Paused(elapsedMs = currentState.elapsedMs)
            }
        }
    }

    /**
     * Записать круг (лап)
     */
    fun recordLap() {
        val currentState = _state.value
        if (currentState is StopwatchState.Running) {
            val currentTime = currentState.elapsedMs
            val lapTimeMs = if (lastLapTime == 0L) {
                currentTime  // Первый круг — время от старта
            } else {
                currentTime - lastLapTime  // Последующие круги — разница
            }

            lastLapTime = currentTime

            val lapNumber = (_laps.value.size + 1)
            val formattedTime = formatTimeUseCase.formatLapTime(lapTimeMs)
            val lap = LapTime(
                lapNumber = lapNumber,
                timeMs = lapTimeMs,
                formattedTime = formattedTime
            )

            _laps.update { currentLaps -> currentLaps + lap }

            // Отправляем событие о записи круга
            scope.launch {
                _events.emit(StopwatchEvent.LapRecorded(lap))
            }
        }
    }

    /**
     * Сбросить секундомер
     */
    fun reset() {
        stopwatchJob?.cancel()
        stopwatchJob = null

        _state.update { StopwatchState.Idle() }
        _laps.update { emptyList() }
        lastLapTime = 0L

        scope.launch {
            _events.emit(StopwatchEvent.Reset)
        }
    }

    /**
     * Запустить таймер с заданным начальным временем
     * Исправлено — теперь точность зависит от системного времени, а не от delay
     */
    private fun startTimer(startElapsedMs: Long) {
        stopwatchJob?.cancel()

        val startTime = timeProvider.now() - startElapsedMs
        println("Stopwatch: startTime = $startTime, startElapsedMs = $startElapsedMs")
        _state.update {
            StopwatchState.Running(
                elapsedMs = startElapsedMs,
                startTime = startTime
            )
        }

        stopwatchJob = scope.launch {
            while (true) {
                delay(16L)  // Только для частоты обновления UI

                val currentState = _state.value
                if (currentState is StopwatchState.Running) {
                    // Точное время из системы
                    val newElapsedMs = timeProvider.now() - currentState.startTime
                    _state.update {
                        StopwatchState.Running(
                            elapsedMs = newElapsedMs,
                            startTime = currentState.startTime
                        )
                    }
                } else {
                    return@launch
                }
            }
        }
    }
    /**
     * Получить отформатированное время для отображения
     * Формат: MM:SS:СС (минуты:секунды:сотые)
     */
    fun getFormattedTime(): String {
        val currentState = _state.value
        val elapsedMs = when (currentState) {
            is StopwatchState.Idle -> currentState.elapsedMs
            is StopwatchState.Running -> currentState.elapsedMs
            is StopwatchState.Paused -> currentState.elapsedMs
        }
        return formatTimeUseCase.formatStopwatchTime(elapsedMs)
    }

    /**
     * Очистка ресурсов
     */
    fun onCleared() {
        stopwatchJob?.cancel()
        stopwatchJob = null
    }
}

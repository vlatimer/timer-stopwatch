package com.example.feature.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.feature.TimerViewModel
import com.example.model.domain.TimerEvent
import com.example.model.domain.TimerState

/**
 * MVVM: View слой
 * Экран таймера обратного отсчета
 *
 * @param viewModel ViewModel таймера
 * @param onTimerFinished события для обработки (например, завершение таймера)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimerScreen(
    viewModel: TimerViewModel,
    onTimerFinished: () -> Unit = {}
) {
    val state by viewModel.state.collectAsState()
    val formattedTime = viewModel.getFormattedTime()
    val progress = viewModel.getProgress()

    // Обработка событий
    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is TimerEvent.TimerFinished -> {
                    onTimerFinished()
                }
                is TimerEvent.Error -> {
                    // Показать ошибку пользователю
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // TimePicker (показываем только когда таймер не активен)
        if (state is TimerState.Idle || state is TimerState.Finished) {
            CustomTimePicker { totalSeconds ->
                viewModel.setTime(totalSeconds)
            }

            Spacer(modifier = Modifier.height(32.dp))
        }


        // Прогресс-индикатор (только когда таймер активен)
        if (state !is TimerState.Idle && state !is TimerState.Finished) {
            Box(
                modifier = Modifier.size(350.dp),
                contentAlignment = Alignment.Center,
            ) {
                // Круговой прогресс
                CircularProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxSize(),
                    strokeWidth = 8.dp,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    color = MaterialTheme.colorScheme.primary
                )

                // Время внутри круга
                TimeDisplay(
                    time = formattedTime,
                )

            }
            Spacer(modifier = Modifier.height(32.dp))
        }

        // Кнопки управления
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            // Кнопка Старт (показываем для Idle и Paused)
            if (state is TimerState.Idle || state is TimerState.Paused || state is TimerState.Finished) {
                Button(
                    onClick = { viewModel.start() },
                    enabled = (state is TimerState.Idle && (state as TimerState.Idle).remainingSeconds > 0) ||
                            state is TimerState.Paused
                ) {
                    Text("Старт", fontSize = 24.sp)
                }
            }

            // Кнопка Пауза (показываем для Running)
            if (state is TimerState.Running) {
                Button(onClick = { viewModel.pause() }) {
                    Text("Пауза", fontSize = 24.sp)
                }
            }

            // Кнопка Сброс (всегда активна, кроме Finished)
            if (state !is TimerState.Finished && state !is TimerState.Idle) {
                Button(onClick = { viewModel.reset() }) {
                    Text("Сброс", fontSize = 24.sp)
                }
            }
        }
    }
}

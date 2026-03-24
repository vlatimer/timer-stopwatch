package com.example.feature

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.feature.components.TimeDisplay
import com.example.model.domain.StopwatchState

/**
 * MVVM: View слой
 * Экран секундомера с прямым отсчетом и записью кругов
 *
 * @param viewModel ViewModel секундомера
 */
@Composable
fun StopwatchScreen(
    viewModel: StopwatchViewModel
) {
    val state by viewModel.state.collectAsState()
    val laps by viewModel.laps.collectAsState()
    val formattedTime = viewModel.getFormattedTime()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Дисплей времени
        TimeDisplay(time = formattedTime)

        Spacer(modifier = Modifier.height(24.dp))

        // Кнопки управления
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            // Кнопка Старт (показываем для Idle и Paused)
            if (state is StopwatchState.Idle || state is StopwatchState.Paused) {
                Button(onClick = { viewModel.start() }) {
                    Text("Старт")
                }
            }

            // Кнопка Пауза (показываем для Running)
            if (state is StopwatchState.Running) {
                Button(onClick = { viewModel.pause() }) {
                    Text("Пауза")
                }
            }

            // Кнопка Круг (только когда секундомер запущен)
            if (state is StopwatchState.Running) {
                Button(onClick = { viewModel.recordLap() }) {
                    Text("Круг")
                }
            }

            // Кнопка Сброс (всегда активна)
            Button(onClick = { viewModel.reset() }) {
                Text("Сброс")
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Список кругов
        if (laps.isNotEmpty()) {
            Text(
                text = "Круги:",
                fontSize = 20.sp,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                items(laps.reversed()) { lap ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Круг ${lap.lapNumber}",
                            fontSize = 16.sp
                        )
                        Text(
                            text = lap.formattedTime,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

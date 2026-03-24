package com.example.feature.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun CustomTimePicker(
    onTimeChanged: (totalSeconds: Int) -> Unit
) {
    var hours by remember { mutableIntStateOf(0) }
    var minutes by remember { mutableIntStateOf(0) }
    var seconds by remember { mutableIntStateOf(0) }

    // Функция для обновления времени в ViewModel
    fun updateTime() {
        val totalSeconds = hours * 3600 + minutes * 60 + seconds
        onTimeChanged(totalSeconds)
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            horizontalArrangement = Arrangement.Center
        ) {
            // Выбор часов
            TimeSelector(
                value = hours,
                onValueChange = { newHours ->
                    hours = newHours
                    updateTime()
                },
                range = 0..23
            )

            Spacer(modifier = Modifier.width(16.dp))

            // Выбор минут
            TimeSelector(
                value = minutes,
                onValueChange = { newMinutes ->
                    minutes = newMinutes
                    updateTime()
                },
                range = 0..59
            )

            Spacer(modifier = Modifier.width(16.dp))

            // Выбор секунд
            TimeSelector(
                value = seconds,
                onValueChange = { newSeconds ->
                    seconds = newSeconds
                    updateTime()
                },
                range = 0..59
            )
        }
    }
}

@Composable
fun TimeSelector(
    value: Int,
    onValueChange: (Int) -> Unit,
    range: IntRange
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Button(
            onClick = {
                val newValue = value + 1
                onValueChange(if (newValue > range.last) range.first else newValue)
            }
        ) {
            Text("+", fontSize = 20.sp)
        }

        Text(
            text = value.toString().padStart(2, '0'),
            fontSize = 36.sp
        )

        Button(
            onClick = {
                val newValue = value - 1
                onValueChange(if (newValue < range.first) range.last else newValue)
            }
        ) {
            Text("-", fontSize = 20.sp)
        }
    }
}

package com.example.model.domain

import kotlinx.serialization.Serializable

@Serializable
data class LapTime(
    val lapNumber: Int,
    val timeMs: Long,
    val formattedTime: String
)

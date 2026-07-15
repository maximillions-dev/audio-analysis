package com.maximillions.audio.analysis.model

data class Beat(
    val positionSeconds: Double,
    val strength: Float,
    val barPosition: Int = 0,
)

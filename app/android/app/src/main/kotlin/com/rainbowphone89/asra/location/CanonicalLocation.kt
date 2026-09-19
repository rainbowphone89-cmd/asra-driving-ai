package com.rainbowphone89.asra.location

data class CanonicalLocation(
    val x: Double,
    val y: Double,
    val coordinateSystem: String = "WGS84",
    val axisOrder: String = "longitude,latitude",
    val unit: String = "degree",
    val horizontalAccuracyMeters: Double?,
    val source: String,
    val resolvedAtEpochMillis: Long,
)

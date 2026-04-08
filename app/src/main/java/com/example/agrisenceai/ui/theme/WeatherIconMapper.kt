package com.example.agrisenceai.ui.theme

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

object WeatherIconMapper {
    fun getIconForCode(code: Int): ImageVector {
        return when (code) {
            0, 1 -> AgriIcons.WbSunny // Sunny / Clear
            2, 3 -> AgriIcons.CloudQueue // Partly Cloudy / Cloudy
            45, 48 -> AgriIcons.CloudQueue // Foggy
            51, 53, 55, 61, 63, 65 -> AgriIcons.WaterDrop // Drizzle / Rain
            71, 73, 75, 77 -> AgriIcons.AcUnit // Snowy
            80, 81, 82 -> AgriIcons.WaterDrop // Rain Showers
            85, 86 -> AgriIcons.AcUnit // Snow Showers
            95, 96, 99 -> AgriIcons.Thunderstorm // Thunderstorm
            else -> AgriIcons.CloudQueue
        }
    }

    fun getDescriptionForCode(code: Int): String {
        return when (code) {
            0 -> "Clear Sky"
            1, 2, 3 -> "Partly Cloudy"
            45, 48 -> "Foggy"
            51, 53, 55 -> "Drizzle"
            61, 63, 65 -> "Rainy"
            71, 73, 75 -> "Snowy"
            77 -> "Snow Grains"
            80, 81, 82 -> "Rain Showers"
            85, 86 -> "Snow Showers"
            95 -> "Thunderstorm"
            96, 99 -> "Thunderstorm with Hail"
            else -> "Cloudy"
        }
    }
}

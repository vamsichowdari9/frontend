package com.example.agrisenceai.data.repository

import com.example.agrisenceai.data.model.ForecastDay
import com.example.agrisenceai.data.model.Weather
import com.example.agrisenceai.data.model.CurrentWeather
import com.example.agrisenceai.data.model.AdviceItem
import com.example.agrisenceai.data.model.HourlyForecast
import com.example.agrisenceai.data.network.WeatherApiService
import android.util.Log
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import kotlin.math.roundToInt

class OpenMeteoWeatherRepository @Inject constructor(
    private val apiService: WeatherApiService
) : WeatherRepository {
    private val TAG = "OpenMeteoWeatherRepo"

    // Simple in-memory cache to prevent Open-Meteo rate limits ("Too many concurrent requests")
    private var cachedWeather: Weather? = null
    private var cachedLocation: String? = null
    private var lastFetchTime = 0L

    private var cachedLat = 13.0827
    private var cachedLong = 80.2707
    private var cachedCityName = "Chennai"
    private var lastGeocodeKey: String? = null

    override suspend fun getWeather(location: String): Weather {
        val searchLocation = if (location.isBlank() || location == "Select District") "Chennai" else location
        
        // Return cached weather if within 10 minutes and same location
        if (cachedWeather != null && cachedLocation == searchLocation && (System.currentTimeMillis() - lastFetchTime) < 10 * 60 * 1000) {
            Log.d(TAG, "Returning CACHED weather for $searchLocation")
            return cachedWeather!!
        }

        Log.d(TAG, "getWeather called for: '$location' (Searching for: '$searchLocation')")

        try {
                // For Chennai or specific Indian districts, refine the search to avoid global duplicates
                val refinedQuery = when {
                    searchLocation.equals("Chennai", ignoreCase = true) -> "Chennai, Tamil Nadu"
                    // If the user hasn't selected a district yet, use a broader Indian context
                    searchLocation == "Tamil Nadu" -> "Tamil Nadu, India"
                    else -> searchLocation
                }
                
                Log.d(TAG, "Searching for location: $refinedQuery")
                val geocodingResponse = apiService.searchLocation(refinedQuery)
                
                // Pick the best match, prioritizing India/Tamil Nadu
                val result = geocodingResponse.results?.find { 
                    it.admin1?.contains("Tamil Nadu", ignoreCase = true) == true || 
                    it.country?.contains("India", ignoreCase = true) == true
                } ?: geocodingResponse.results?.firstOrNull()
                
                if (result != null) {
                    cachedLat = result.latitude
                    cachedLong = result.longitude
                    cachedCityName = result.name ?: searchLocation
                    lastGeocodeKey = searchLocation
                    Log.d(TAG, "Geocoding SUCCESS: Found $cachedCityName at ($cachedLat, $cachedLong) in ${result.admin1}, ${result.country}")
                } else {
                    Log.w(TAG, "Geocoding returned NO RESULTS for $searchLocation.")
                }
                kotlinx.coroutines.delay(500) // Small delay to avoid concurrent api strikes
        } catch (e: Exception) {
            Log.e(TAG, "Geocoding FAILED for $searchLocation", e)
        }
        
        return try {
            Log.d(TAG, "Fetching forecast for ($cachedLat, $cachedLong)...")
            val response = apiService.getForecast(cachedLat, cachedLong)
            
            val current = response.current
            val daily = response.daily
            
            Log.d(TAG, "Forecast fetched successfully. Temp: ${current.temperature}")

            val forecastList = mutableListOf<ForecastDay>()
            // Process next 5 days
            for (i in 0 until minOf(5, daily.time.size)) {
                forecastList.add(
                    ForecastDay(
                        day = getDayName(daily.time[i]),
                        condition = mapWmoCode(daily.weatherCodes[i]),
                        maxTemp = "${daily.maxTemps[i].roundToInt()}°",
                        minTemp = "${daily.minTemps[i].roundToInt()}°",
                        weatherCode = daily.weatherCodes[i]
                    )
                )
            }

            val hourlyList = mutableListOf<com.example.agrisenceai.data.model.HourlyForecast>()
            response.hourly?.let { hourly ->
                // Next 24 hours
                for (i in 0 until minOf(24, hourly.time.size)) {
                    hourlyList.add(
                        com.example.agrisenceai.data.model.HourlyForecast(
                            time = formatTime(hourly.time[i]),
                            temperature = "${hourly.temperatures[i].roundToInt()}°",
                            weatherCode = hourly.weatherCodes[i]
                        )
                    )
                }
            }

            Weather(
                temperature = "${current.temperature.roundToInt()}°C",
                condition = mapWmoCode(current.weatherCode),
                location = cachedCityName,
                humidity = "${current.humidity.roundToInt()}%",
                windSpeed = "${current.windSpeed} km/h",
                rain = "${current.precipitation}mm",
                forecast = forecastList,
                hourly = hourlyList,
                advice = generateAdvice(current, hourlyList),
                iconRes = 0, // Icons handled by WeatherIconMapper via weatherCode
                weatherCode = current.weatherCode
            )
        } catch (e: Exception) {
            Log.e(TAG, "Forecast API call FAILED", e)
            e.printStackTrace()
            // Fallback to error/mock data if API fails
            Weather(
                temperature = "--",
                condition = "Error",
                location = "Unknown",
                humidity = "--",
                windSpeed = "--",
                rain = "--",
                iconRes = com.example.agrisenceai.R.drawable.weather_sun_cloud // Fallback
            )
        }
    }

    private fun mapWmoCode(code: Int): String {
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

    private fun getDayName(dateStr: String): String {
        return try {
             // Handle java.time.LocalDate compatibility if needed, but minSdk 24 supports basics with desugaring usually.
             // If desugaring is not enabled, we might need simple string parsing.
             // Assuming API returns YYYY-MM-DD
             if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                 LocalDate.parse(dateStr).dayOfWeek.name.take(3).lowercase().replaceFirstChar { it.uppercase() }
             } else {
                 val parts = dateStr.split("-")
                 if(parts.size == 3) "${parts[2]}/${parts[1]}" else dateStr
             }
        } catch (e: Exception) {
            dateStr
        }
    }

    private fun formatTime(isoTime: String): String {
        return try {
            val dateTime = java.time.LocalDateTime.parse(isoTime)
            dateTime.format(java.time.format.DateTimeFormatter.ofPattern("h a"))
        } catch (e: Exception) {
            isoTime.split("T").lastOrNull() ?: isoTime
        }
    }

    private fun generateAdvice(current: CurrentWeather, hourly: List<com.example.agrisenceai.data.model.HourlyForecast>): List<com.example.agrisenceai.data.model.AdviceItem> {
        val advice = mutableListOf<com.example.agrisenceai.data.model.AdviceItem>()
        
        // 1. Field Work
        if (current.precipitation > 0.5) {
            advice.add(com.example.agrisenceai.data.model.AdviceItem("Heavy rain detected; postpone field work", true))
        } else {
            advice.add(com.example.agrisenceai.data.model.AdviceItem("Good conditions for field work today", false))
        }

        // 2. Pesticide / Spraying
        val willRainSoon = hourly.take(6).any { it.weatherCode in listOf(51, 53, 55, 61, 63, 65, 80, 81, 82, 95, 96, 99) }
        if (willRainSoon) {
            advice.add(com.example.agrisenceai.data.model.AdviceItem("Avoid spraying if rain is expected in 6h", true))
        } else {
            advice.add(com.example.agrisenceai.data.model.AdviceItem("Conditions ideal for applying fertilizers", false))
        }

        // 3. Irrigation
        if (current.temperature > 35.0) {
            advice.add(com.example.agrisenceai.data.model.AdviceItem("Extreme heat; irrigate late in the evening", true))
        } else if (current.temperature > 30.0) {
            advice.add(com.example.agrisenceai.data.model.AdviceItem("Consider irrigation to maintain soil moisture", false))
        }

        // 4. Wind Alert
        if (current.windSpeed > 20.0) {
            advice.add(com.example.agrisenceai.data.model.AdviceItem("Strong winds; protect sensitive young crops", true))
        }

        return advice.take(4)
    }
}

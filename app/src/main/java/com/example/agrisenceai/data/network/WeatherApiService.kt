package com.example.agrisenceai.data.network

import com.example.agrisenceai.data.model.WeatherResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface WeatherApiService {
    @GET("v1/forecast")
    suspend fun getForecast(
        @Query("latitude") lat: Double,
        @Query("longitude") long: Double,
        @Query("current") current: String = "temperature_2m,relative_humidity_2m,wind_speed_10m,weather_code,precipitation",
        @Query("hourly") hourly: String = "temperature_2m,weather_code",
        @Query("daily") daily: String = "weather_code,temperature_2m_max,temperature_2m_min,rain_sum",
        @Query("timezone") timezone: String = "auto"
    ): WeatherResponse

    @retrofit2.http.GET("https://geocoding-api.open-meteo.com/v1/search")
    suspend fun searchLocation(
        @retrofit2.http.Query("name") name: String,
        @retrofit2.http.Query("count") count: Int = 1,
        @retrofit2.http.Query("language") language: String = "en",
        @retrofit2.http.Query("format") format: String = "json"
    ): com.example.agrisenceai.data.model.GeocodingResponse
}

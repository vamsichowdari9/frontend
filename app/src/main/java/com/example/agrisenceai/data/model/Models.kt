package com.example.agrisenceai.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

data class Weather(
    val temperature: String,
    val condition: String,
    val location: String,
    val humidity: String,
    val windSpeed: String,
    val rain: String = "0mm",
    val forecast: List<ForecastDay> = emptyList(),
    val hourly: List<HourlyForecast> = emptyList(),
    val advice: List<AdviceItem> = emptyList(),
    val iconRes: Int, // Resource ID for weather icon
    val weatherCode: Int = 0 // WMO Code for dynamic icons
)

data class AdviceItem(
    val text: String,
    val isWarning: Boolean = false
)

data class HourlyForecast(
    val time: String,
    val temperature: String,
    val weatherCode: Int = 0
)

data class ForecastDay(
    val day: String,
    val condition: String,
    val maxTemp: String,
    val minTemp: String,
    val iconRes: Int? = null,
    val weatherCode: Int = 0
)

@Entity(tableName = "disease_history")
data class Disease(
    @PrimaryKey
    val id: String,
    val name: String,
    val confidence: Float,
    val description: String,
    val symptoms: String,
    val causes: String,
    val cure: List<String>,
    val pesticides: List<String>,
    val fertilizers: List<String>,
    val plantName: String,
    val severity: String,
    val date: String,
    val imageUrl: String // Or Uri
)

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey
    val phoneNumber: String = "", // Used as ID
    val userId: String? = null, // Backend Database ID
    val name: String = "",
    val state: String = "",
    val district: String = "",
    val village: String = "",
    val role: String = "Farmer",
    val password: String = "", // Added for login validation
    val shopName: String? = null,
    val shopImageUri: String? = null,
    val isShopActive: Boolean = true
)

sealed class ScanResult {
    data class Success(val disease: Disease) : ScanResult()
    data class NotAPlant(val message: String = "Not a plant image.") : ScanResult()
    data class Error(val message: String) : ScanResult()
}

data class Shop(
    val id: String,
    val name: String,
    val location: String,
    val phone: String,
    val productsAvailable: String,
    val village: String,
    val district: String = "",
    val state: String = "",
    val ownerName: String,
    val address: String,
    val imageUri: String? = null,
    val products: List<Product> = emptyList(),
    val isActive: Boolean = true
)

@Entity(tableName = "products")
data class Product(
    @PrimaryKey
    val id: String,
    val name: String,
    val category: String,
    val price: String,
    val inStock: Boolean,
    val imageUri: String? = null
)

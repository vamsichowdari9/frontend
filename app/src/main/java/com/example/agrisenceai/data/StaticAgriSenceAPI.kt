package com.example.agrisenceai.data

import com.example.agrisenceai.data.model.*
import com.example.agrisenceai.data.repository.DiseaseRepository
import com.example.agrisenceai.data.repository.ShopRepository
import com.example.agrisenceai.data.repository.WeatherRepository
import com.example.agrisenceai.data.repository.UserProfileRepository
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

/**
 * StaticAgriSenceAPI provides a non-reactive, imperative entry point to the app's core business logic.
 * This is useful for backend integrations, testing logic in isolation, or performing actions
 * without observing state changes.
 */
@Singleton
class StaticAgriSenceAPI @Inject constructor(
    private val diseaseRepository: com.example.agrisenceai.data.repository.DiseaseRepository,
    private val weatherRepository: com.example.agrisenceai.data.repository.WeatherRepository,
    private val shopRepository: com.example.agrisenceai.data.repository.ShopRepository,
    private val userProfileRepository: com.example.agrisenceai.data.repository.UserProfileRepository,
    private val authRepository: com.example.agrisenceai.data.repository.AuthRepository
) {
    /**
     * Authenticates a user with phone number and password.
     */
    suspend fun login(phoneNumber: String, password: String, role: String = "Farmer"): Result<String> {
        return authRepository.login(phoneNumber, password, role)
    }

    /**
     * Registers a new user.
     */
    suspend fun signup(
        fullName: String,
        phoneNumber: String,
        role: String,
        state: String,
        district: String,
        village: String,
        password: String
    ): Result<String> {
        return authRepository.signup(fullName, phoneNumber, role, state, district, village, password)
    }

    /**
     * Diagnoses a plant from an image URI and returns the result.
     */
    suspend fun diagnosePlant(imageUri: String): ScanResult {
        return diseaseRepository.scanDisease(imageUri)
    }

    /**
     * Fetches current weather for a specific location.
     */
    suspend fun fetchWeather(location: String): Weather {
        return weatherRepository.getWeather(location)
    }

    /**
     * Searches for nearby shops based on a query.
     */
    suspend fun findNearbyShops(query: String, village: String? = null): List<Shop> {
        return shopRepository.getShops(query, village).first()
    }

    /**
     * Sends a password reset link to the given phone number.
     */
    suspend fun sendResetLink(phoneNumber: String): Result<String> {
        return authRepository.sendResetLink(phoneNumber)
    }

    /**
     * Validates a phone number for 10 digits.
     */
    fun validatePhone(phoneNumber: String): Boolean {
        return phoneNumber.length == 10 && phoneNumber.all { it.isDigit() }
    }

    /**
     * Updates the user's profile information.
     */
    suspend fun updateUserProfile(name: String, village: String, state: String) {
        val current = userProfileRepository.getUserProfile().first()
        userProfileRepository.updateUserProfile(
            current.copy(name = name, village = village, state = state)
        )
    }

    /**
     * Retrieves all products available in the shop.
     */
    suspend fun getShopProducts(shopId: String): List<com.example.agrisenceai.data.model.Product> {
        return shopRepository.getShopById(shopId).first()?.products ?: emptyList()
    }

    /**
     * Registers or updates a vendor's shop profile.
     */
    suspend fun updateShopProfile(shop: com.example.agrisenceai.data.model.Shop) {
        // Placeholder for future vendor logic implementation
    }

    /**
     * Retrieves the history of diagnosed diseases.
     */
    suspend fun getDiagnosisHistory(): List<Disease> {
        return diseaseRepository.getHistory().first()
    }

    /**
     * Provides high-level statistics about the platform's current state.
     */
    suspend fun getPlatformStats(): Map<String, Any> {
        val history = getDiagnosisHistory()
        val shops = findNearbyShops("")
        val profile = userProfileRepository.getUserProfile().first()
        
        return mapOf(
            "total_scans" to history.size,
            "nearby_shops_count" to shops.size,
            "user_name" to profile.name,
            "last_scan_date" to (history.firstOrNull()?.date ?: "N/A"),
            "system_status" to "Healthy"
        )
    }
}

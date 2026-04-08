package com.example.agrisenceai.data.repository

import com.example.agrisenceai.data.model.Disease
import com.example.agrisenceai.data.model.Weather
import kotlinx.coroutines.flow.Flow

interface WeatherRepository {
    suspend fun getWeather(location: String): Weather
}

interface DiseaseRepository {
    suspend fun scanDisease(imageUri: String): com.example.agrisenceai.data.model.ScanResult
    fun getHistory(): Flow<List<Disease>>
    fun getDiseaseById(id: String): Flow<Disease?>
    suspend fun addDisease(disease: Disease)
    suspend fun clearHistory()
}

interface UserProfileRepository {
    fun getProfilePicture(): Flow<String?>
    suspend fun updateProfilePicture(uri: String)
    fun getUserProfile(): Flow<com.example.agrisenceai.data.model.UserProfile>
    suspend fun updateUserProfile(profile: com.example.agrisenceai.data.model.UserProfile)
}

interface AuthRepository {
    suspend fun signup(
        fullName: String,
        phoneNumber: String,
        role: String,
        state: String,
        district: String,
        village: String,
        password: String
    ): Result<String>
    
    suspend fun login(phoneNumber: String, password: String, role: String): Result<String>

    suspend fun sendResetLink(phoneNumber: String): Result<String>

    suspend fun changePassword(phoneNumber: String, currentPassword: String, newPassword: String): Result<String>

    suspend fun deleteAccount(userId: String, role: String): Result<String>
}


interface ShopRepository {
    fun getShops(query: String, village: String?): Flow<List<com.example.agrisenceai.data.model.Shop>>
    fun getVillages(): Flow<List<String>>
    fun getShopById(shopId: String): Flow<com.example.agrisenceai.data.model.Shop?>
    suspend fun registerShop(
        name: String,
        ownerName: String,
        phone: String,
        state: String,
        district: String,
        village: String,
        password: String
    ): Result<String>

    /**
     * Fetch nearby agricultural shops from OpenStreetMap Overpass API and registered vendors.
     * @param lat Latitude of the search center
     * @param lon Longitude of the search center
     * @param district User's district for backend filtering
     * @param state User's state for backend filtering
     * @param radiusKm Search radius in kilometers (default 15)
     * @return List of Shop objects found nearby
     */
    suspend fun getNearbyShops(
        lat: Double, 
        lon: Double, 
        district: String, 
        state: String, 
        radiusKm: Int = 15
    ): List<com.example.agrisenceai.data.model.Shop>
}

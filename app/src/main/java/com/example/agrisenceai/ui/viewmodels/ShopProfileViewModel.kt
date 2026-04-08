package com.example.agrisenceai.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.agrisenceai.data.db.UserDao
import com.example.agrisenceai.data.model.Shop
import com.example.agrisenceai.data.model.UserProfile
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

import com.example.agrisenceai.data.network.BackendApiService
import kotlinx.coroutines.flow.collectLatest

import com.example.agrisenceai.data.repository.AuthRepository

@HiltViewModel
class ShopProfileViewModel @Inject constructor(
    private val userDao: UserDao,
    private val apiService: BackendApiService,
    private val authRepository: AuthRepository
) : ViewModel() {


    private val _shopProfile = MutableStateFlow(
        Shop(
            id = "vendor_1",
            name = "My Shop",
            location = "",
            phone = "",
            productsAvailable = "0 Products Available",
            village = "",
            district = "",
            state = "",
            ownerName = "",
            address = ""
        )
    )
    val shopProfile: StateFlow<Shop> = _shopProfile.asStateFlow()

    init {
        loadShopFromProfile()
    }

    private fun loadShopFromProfile() {
        viewModelScope.launch {
            userDao.getUserProfile().collectLatest { profile ->
                if (profile != null) {
                    val ownerId = profile.userId?.toIntOrNull() ?: profile.phoneNumber.hashCode()
                    var productsText = "0 Products Available"
                    
                    try {
                        val response = apiService.getVendorProducts(ownerId)
                        if (response.isSuccessful) {
                            val count = response.body()?.products?.size ?: 0
                            productsText = if (count == 1) "1 Product Available" else "$count Products Available"
                        }
                    } catch (e: Exception) {
                        // Fallback to 0 if offline or error
                    }

                    val locationString = listOfNotNull(
                        profile.district.takeIf { it.isNotBlank() },
                        profile.state.takeIf { it.isNotBlank() }
                    ).joinToString(", ")

                    val addressString = listOfNotNull(
                        profile.village.takeIf { it.isNotBlank() },
                        profile.district.takeIf { it.isNotBlank() },
                        profile.state.takeIf { it.isNotBlank() }
                    ).joinToString(", ")

                    _shopProfile.value = Shop(
                        id = profile.phoneNumber,
                        name = if (!profile.shopName.isNullOrBlank()) profile.shopName else "My Shop",
                        location = locationString,
                        phone = formatPhoneNumber(profile.phoneNumber),
                        productsAvailable = productsText,
                        village = profile.village,
                        district = profile.district,
                        state = profile.state,
                        ownerName = profile.name,
                        address = addressString,
                        imageUri = profile.shopImageUri,
                        isActive = profile.isShopActive
                    )
                }
            }
        }
    }

    private fun formatPhoneNumber(phone: String): String {
        return if (phone.startsWith("+91")) phone else "+91 $phone"
    }

    fun updateAndSaveShopProfile(updatedShop: Shop) {
        _shopProfile.value = updatedShop
        viewModelScope.launch {
            val currentProfile = userDao.getUserProfile().first()
            if (currentProfile != null) {
                val updatedProfile = currentProfile.copy(
                    name = updatedShop.ownerName,
                    state = updatedShop.state,
                    district = updatedShop.district,
                    village = updatedShop.village,
                    shopName = updatedShop.name,
                    phoneNumber = updatedShop.phone.replace("+91 ", "").trim(),
                    shopImageUri = updatedShop.imageUri,
                    isShopActive = updatedShop.isActive
                )
                userDao.insertUser(updatedProfile)
            }
        }
    }

    fun updateShopImage(uri: String) {
        val updatedShop = _shopProfile.value.copy(imageUri = uri)
        updateAndSaveShopProfile(updatedShop)
    }

    fun toggleShopStatus(isActive: Boolean) {
        val updatedShop = _shopProfile.value.copy(isActive = isActive)
        updateAndSaveShopProfile(updatedShop)
    }

    fun logout() {
        viewModelScope.launch {
            userDao.clearUser()
        }
    }

    suspend fun deleteAccount(): Result<String> {
        val currentProfile = userDao.getUserProfile().first()
        return if (currentProfile != null) {
            authRepository.deleteAccount(currentProfile.userId ?: "", currentProfile.role)
        } else {
            Result.failure(Exception("User profile not found"))
        }
    }
}


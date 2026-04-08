package com.example.agrisenceai.ui.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.agrisenceai.data.repository.ShopRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RegisterShopViewModel @Inject constructor(
    private val shopRepository: ShopRepository
) : ViewModel() {

    var isLoading by mutableStateOf(false)
        private set

    var registerSuccess by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    // Validation errors
    var shopNameError by mutableStateOf<String?>(null)
    var ownerNameError by mutableStateOf<String?>(null)
    var phoneError by mutableStateOf<String?>(null)
    var stateError by mutableStateOf<String?>(null)
    var districtError by mutableStateOf<String?>(null)
    var villageError by mutableStateOf<String?>(null)
    var passwordError by mutableStateOf<String?>(null)
    var confirmPasswordError by mutableStateOf<String?>(null)

    fun clearError(field: String) {
        when (field) {
            "name" -> shopNameError = null
            "owner" -> ownerNameError = null
            "phone" -> phoneError = null
            "state" -> stateError = null
            "district" -> districtError = null
            "village" -> villageError = null
            "password" -> passwordError = null
            "confirmPassword" -> confirmPasswordError = null
        }
    }


    fun registerShop(
        name: String,
        ownerName: String,
        phone: String,
        state: String,
        district: String,
        village: String,
        password: String,
        confirmPass: String
    ) {
        if (!validateFields(name, ownerName, phone, state, district, village, password, confirmPass)) {
            return
        }

        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            
            val result = shopRepository.registerShop(
                name = name,
                ownerName = ownerName,
                phone = phone,
                state = state,
                district = district,
                village = village,
                password = password
            )
            
            if (result.isSuccess) {
                registerSuccess = true
            } else {
                errorMessage = result.exceptionOrNull()?.message ?: "Registration failed"
            }
            isLoading = false
        }
    }

    private fun validateFields(
        name: String,
        owner: String,
        phone: String,
        state: String,
        district: String,
        village: String,
        password: String,
        confirmPass: String
    ): Boolean {
        var isValid = true

        if (name.isBlank()) {
            shopNameError = "Shop name is required"
            isValid = false
        } else shopNameError = null

        if (owner.isBlank()) {
            ownerNameError = "Owner name is required"
            isValid = false
        } else if (!owner.all { it.isLetter() || it.isWhitespace() }) {
            ownerNameError = "Only characters are allowed"
            isValid = false
        } else ownerNameError = null


        if (phone.length != 10 || !phone.all { it.isDigit() }) {
            phoneError = "Enter a valid 10-digit phone number"
            isValid = false
        } else phoneError = null

        if (state == "Select State") {
            stateError = "Please select a state"
            isValid = false
        } else stateError = null

        if (district == "Select District") {
            districtError = "Please select a district"
            isValid = false
        } else districtError = null

        if (village == "Select Village" || village.isBlank()) {
            villageError = "Please enter your village"
            isValid = false
        } else villageError = null

        if (password.length < 6) {
            passwordError = "Password must be at least 6 characters"
            isValid = false
        } else passwordError = null

        if (confirmPass != password) {
            confirmPasswordError = "Passwords do not match"
            isValid = false
        } else confirmPasswordError = null

        return isValid
    }
}

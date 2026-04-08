package com.example.agrisenceai.ui.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.agrisenceai.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ResetPasswordViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    var isLoading by mutableStateOf(false)
        private set

    var resetSuccess by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var phoneNumberError by mutableStateOf<String?>(null)
        private set

    fun sendResetLink(phoneNumber: String) {
        if (!validatePhone(phoneNumber)) return

        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            
            val result = authRepository.sendResetLink(phoneNumber)
            
            if (result.isSuccess) {
                resetSuccess = true
            } else {
                errorMessage = result.exceptionOrNull()?.message ?: "Failed to send reset link"
            }
            isLoading = false
        }
    }

    private fun validatePhone(phone: String): Boolean {
        return when {
            phone.isBlank() -> {
                phoneNumberError = "Phone number is required"
                false
            }
            phone.length != 10 || !phone.all { it.isDigit() } -> {
                phoneNumberError = "Enter a valid 10-digit phone number"
                false
            }
            else -> {
                phoneNumberError = null
                true
            }
        }
    }
}

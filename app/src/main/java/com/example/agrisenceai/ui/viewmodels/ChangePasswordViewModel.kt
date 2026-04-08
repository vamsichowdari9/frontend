package com.example.agrisenceai.ui.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.agrisenceai.data.repository.AuthRepository
import com.example.agrisenceai.data.repository.UserProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChangePasswordViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val userProfileRepository: UserProfileRepository
) : ViewModel() {

    var isLoading by mutableStateOf(false)
        private set
        
    var errorMessage by mutableStateOf<String?>(null)
        private set
        
    var successMessage by mutableStateOf<String?>(null)
        private set

    fun changePassword(currentPassword: String, newPassword: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            successMessage = null
            
            try {
                // Get current user's phone number
                val userProfile = userProfileRepository.getUserProfile().first()
                val phoneNumber = userProfile.phoneNumber
                
                val result = authRepository.changePassword(
                    phoneNumber = phoneNumber,
                    currentPassword = currentPassword,
                    newPassword = newPassword
                )
                
                result.fold(
                    onSuccess = {
                        successMessage = "Password changed successfully"
                        onSuccess()
                    },
                    onFailure = { error ->
                        errorMessage = error.message ?: "Failed to change password"
                    }
                )
            } catch (e: Exception) {
                errorMessage = "An unexpected error occurred: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }
    
    fun clearError() {
        errorMessage = null
    }
}

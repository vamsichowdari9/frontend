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
class SignupViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    var isLoading by mutableStateOf(false)
        private set

    var signupSuccess by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun signup(
        fullName: String,
        phoneNumber: String,
        state: String,
        district: String,
        village: String,
        password: String
    ) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            
            val result = authRepository.signup(
                fullName = fullName,
                phoneNumber = phoneNumber,
                role = "Farmer", // Default role for this screen
                state = state,
                district = district,
                village = village,
                password = password
            )
            
            if (result.isSuccess) {
                signupSuccess = true
            } else {
                errorMessage = result.exceptionOrNull()?.message ?: "Signup failed"
            }
            isLoading = false
        }
    }
}

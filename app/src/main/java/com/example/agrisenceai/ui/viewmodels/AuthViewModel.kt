package com.example.agrisenceai.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dagger.hilt.android.lifecycle.HiltViewModel
import com.example.agrisenceai.data.repository.AuthRepository
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class LoginState {
    object Idle : LoginState()
    object Loading : LoginState()
    data class Success(val message: String) : LoginState()
    data class Error(val message: String) : LoginState()
}

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    var phoneNumber by mutableStateOf("")
        private set

    var phoneNumberError by mutableStateOf<String?>(null)
        private set

    var passwordError by mutableStateOf<String?>(null)
        private set


    var loginState by mutableStateOf<LoginState>(LoginState.Idle)
        private set

    var isLoading by mutableStateOf(false)
        private set

    fun onPhoneNumberChange(newValue: String) {
        if (newValue.length <= 10 && newValue.all { it.isDigit() }) {
             phoneNumber = newValue
             phoneNumberError = null // Reset error while typing
        }
    }

    fun onPasswordChange() {
        passwordError = null
    }


    fun isPhoneNumberValid(): Boolean {
        return if (phoneNumber.length == 10) {
            phoneNumberError = null
            true
        } else {
            phoneNumberError = "Phone number must be exactly 10 digits"
            false
        }
    }

    fun login(password: String, role: String = "Farmer") {
        if (!isPhoneNumberValid()) return
        if (password.isBlank()) {
            passwordError = "Password cannot be empty"
            return
        }
        passwordError = null


        viewModelScope.launch {
            loginState = LoginState.Loading
            isLoading = true
            val result = authRepository.login(phoneNumber, password, role)
            isLoading = false
            
            result.onSuccess {
                loginState = LoginState.Success(it)
            }.onFailure {
                loginState = LoginState.Error(it.message ?: "Login failed")
            }
        }
    }

    fun resetLoginState() {
        loginState = LoginState.Idle
    }

    fun sendResetLink(onSuccess: () -> Unit, onFailure: (String) -> Unit) {
        if (!isPhoneNumberValid()) return
        
        viewModelScope.launch {
            isLoading = true
            val result = authRepository.sendResetLink(phoneNumber)
            isLoading = false
            
            result.onSuccess {
                onSuccess()
            }.onFailure {
                phoneNumberError = it.message
                onFailure(it.message ?: "Failed to send reset link")
            }
        }
    }
}

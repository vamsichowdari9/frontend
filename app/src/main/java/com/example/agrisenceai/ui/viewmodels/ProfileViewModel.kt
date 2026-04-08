package com.example.agrisenceai.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.agrisenceai.data.repository.UserProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

import com.example.agrisenceai.data.repository.AuthRepository

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val repository: UserProfileRepository,
    private val authRepository: AuthRepository
) : ViewModel() {


    val profilePictureUri: StateFlow<String?> = repository.getProfilePicture()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    val userProfile: StateFlow<com.example.agrisenceai.data.model.UserProfile> = 
        repository.getUserProfile()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = com.example.agrisenceai.data.model.UserProfile()
            )

    fun updateProfilePicture(uri: String) {
        viewModelScope.launch {
            repository.updateProfilePicture(uri)
        }
    }

    fun updateUserProfile(profile: com.example.agrisenceai.data.model.UserProfile) {
        viewModelScope.launch {
            repository.updateUserProfile(profile)
        }
    }

    suspend fun deleteAccount(): Result<String> {
        val user = userProfile.value
        return authRepository.deleteAccount(user.userId ?: "", user.role)
    }
}


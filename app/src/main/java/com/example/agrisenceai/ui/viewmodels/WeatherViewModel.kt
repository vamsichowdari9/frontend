package com.example.agrisenceai.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.agrisenceai.data.model.Weather
import com.example.agrisenceai.data.repository.WeatherRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WeatherViewModel @Inject constructor(
    private val weatherRepository: WeatherRepository,
    private val userProfileRepository: com.example.agrisenceai.data.repository.UserProfileRepository
) : ViewModel() {

    private val _weatherState = MutableStateFlow<WeatherState>(WeatherState.Loading)
    val weatherState = _weatherState.asStateFlow()

    init {
        // Automatically load weather based on user's profile district
        viewModelScope.launch {
            userProfileRepository.getUserProfile().collect { profile ->
                loadWeather(profile.district)
            }
        }
    }

    fun loadWeather(location: String) {
        viewModelScope.launch {
            _weatherState.value = WeatherState.Loading
            try {
                // Now uses the actual location (e.g. District) from profile
                val weather = weatherRepository.getWeather(location) 
                _weatherState.value = WeatherState.Success(weather)
            } catch (e: Exception) {
                _weatherState.value = WeatherState.Error(e.message ?: "Failed to load weather")
                e.printStackTrace()
            }
        }
    }
}

sealed class WeatherState {
    object Loading : WeatherState()
    data class Success(val weather: Weather) : WeatherState()
    data class Error(val message: String) : WeatherState()
}

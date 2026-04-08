package com.example.agrisenceai.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.agrisenceai.data.model.Shop
import com.example.agrisenceai.data.network.WeatherApiService
import com.example.agrisenceai.data.repository.ShopRepository
import com.example.agrisenceai.data.repository.UserProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class NearbyShopsUiState {
    object Loading : NearbyShopsUiState()
    data class Success(val shops: List<Shop>) : NearbyShopsUiState()
    data class Error(val message: String) : NearbyShopsUiState()
}

@HiltViewModel
class NearbyShopsViewModel @Inject constructor(
    private val shopRepository: ShopRepository,
    private val userProfileRepository: UserProfileRepository,
    private val weatherApiService: WeatherApiService
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _uiState = MutableStateFlow<NearbyShopsUiState>(NearbyShopsUiState.Loading)
    val uiState = _uiState.asStateFlow()

    val villages: StateFlow<List<String>> = shopRepository.getVillages()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        refreshShops()
    }

    fun refreshShops() {
        viewModelScope.launch {
            _uiState.value = NearbyShopsUiState.Loading
            try {
                // 1. Get user profile to find district
                val profile = userProfileRepository.getUserProfile().first()
                val district = if (profile.district.isNotBlank()) profile.district else "Chennai"
                val state = profile.state

                // 2. Geocode district to get lat/lon
                val geocodingResponse = weatherApiService.searchLocation(district)
                val result = geocodingResponse.results?.firstOrNull()
                
                val lat = result?.latitude ?: 13.0827 // Default to Chennai if geocoding fails
                val lon = result?.longitude ?: 80.2707

                // 3. Fetch nearby shops from OSM Overpass API and Backyard Backend
                val nearbyShops = shopRepository.getNearbyShops(lat, lon, district, state)
                
                _uiState.value = NearbyShopsUiState.Success(nearbyShops)
            } catch (e: Exception) {
                _uiState.value = NearbyShopsUiState.Error(e.message ?: "Failed to load shops")
            }
        }
    }

    val filteredShops: StateFlow<List<Shop>> = combine(uiState, _searchQuery) { state, query ->
        when (state) {
            is NearbyShopsUiState.Success -> {
                if (query.isBlank()) state.shops
                else state.shops.filter { it.name.contains(query, ignoreCase = true) || it.address.contains(query, ignoreCase = true) }
            }
            else -> emptyList()
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }
}


package com.example.agrisenceai.ui.viewmodels

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.agrisenceai.data.model.Shop
import com.example.agrisenceai.data.network.WeatherApiService
import com.example.agrisenceai.data.repository.ShopRepository
import com.example.agrisenceai.data.repository.UserProfileRepository
import com.example.agrisenceai.utils.LocationHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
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
    private val weatherApiService: WeatherApiService,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _uiState = MutableStateFlow<NearbyShopsUiState>(NearbyShopsUiState.Loading)
    val uiState = _uiState.asStateFlow()

    // Holds the user's real GPS coordinates (lat, lon)
    private val _userLocation = MutableStateFlow<Pair<Double, Double>?>(null)
    val userLocation = _userLocation.asStateFlow()

    val villages: StateFlow<List<String>> = shopRepository.getVillages()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        refreshShops()
    }

    fun refreshShops() {
        viewModelScope.launch {
            _uiState.value = NearbyShopsUiState.Loading
            try {
                // 1. Try to get real device GPS first
                val location = LocationHelper.getCurrentLocation(context)

                val lat: Double
                val lon: Double

                if (location != null) {
                    lat = location.latitude
                    lon = location.longitude
                    _userLocation.value = Pair(lat, lon)
                } else {
                    // 2. Fallback: geocode the user's registered district
                    val profile = userProfileRepository.getUserProfile().first()
                    val district = if (profile.district.isNotBlank()) profile.district else "Chennai"
                    val geocodingResponse = weatherApiService.searchLocation(district)
                    val result = geocodingResponse.results?.firstOrNull()
                    lat = result?.latitude ?: 13.0827
                    lon = result?.longitude ?: 80.2707
                    _userLocation.value = Pair(lat, lon)
                }

                // 3. Get user district/state for backend vendor query
                val profile = userProfileRepository.getUserProfile().first()
                val district = if (profile.district.isNotBlank()) profile.district else "Chennai"
                val state = profile.state

                // 4. Fetch nearby shops (Overpass 5km + backend vendors)
                val nearbyShops = shopRepository.getNearbyShops(lat, lon, district, state, radiusKm = 5)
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
                else state.shops.filter {
                    it.name.contains(query, ignoreCase = true) ||
                    it.address.contains(query, ignoreCase = true)
                }
            }
            else -> emptyList()
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }
}

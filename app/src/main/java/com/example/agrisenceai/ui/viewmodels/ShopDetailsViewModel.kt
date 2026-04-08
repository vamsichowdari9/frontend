package com.example.agrisenceai.ui.viewmodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.agrisenceai.data.model.Shop
import com.example.agrisenceai.data.repository.ShopRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import javax.inject.Inject

@HiltViewModel
class ShopDetailsViewModel @Inject constructor(
    private val shopRepository: ShopRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val shopId: String = checkNotNull(savedStateHandle["shopId"])

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    val shop: StateFlow<Shop?> = shopRepository.getShopById(shopId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val filteredProducts = combine(shop, _searchQuery) { shop, query ->
        if (shop == null) emptyList()
        else if (query.isEmpty()) shop.products
        else shop.products.filter { it.name.contains(query, ignoreCase = true) || it.category.contains(query, ignoreCase = true) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }
}

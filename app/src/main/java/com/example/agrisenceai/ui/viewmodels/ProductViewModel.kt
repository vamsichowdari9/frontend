package com.example.agrisenceai.ui.viewmodels

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.agrisenceai.data.db.ProductDao
import com.example.agrisenceai.data.model.Product
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

import android.util.Log
import com.example.agrisenceai.data.db.UserDao
import com.example.agrisenceai.data.network.BackendApiService
import com.example.agrisenceai.data.network.DeleteProductRequest
import com.example.agrisenceai.data.network.SaveProductRequest
import kotlinx.coroutines.flow.firstOrNull

@HiltViewModel
class ProductViewModel @Inject constructor(
    private val productDao: ProductDao,
    private val userDao: UserDao,
    private val backendApiService: BackendApiService
) : ViewModel() {
    
    // Observable list of products from the database
    val products: StateFlow<List<Product>> = productDao.getAllProducts()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private suspend fun getOwnerId(): Int? {
        val user = userDao.getUserProfile().firstOrNull()
        return user?.phoneNumber?.filter { it.isDigit() }?.takeLast(10)?.toIntOrNull() // using int representation of phone as proxy or actual ID if string isn't too large?
        // Wait, max int in Java is 2,147,483,647. Phone number is 10 digits. It will overflow!
        // We should just hash it or keep it as string if the DB allowed, but in our DB we defined owner_id as Int! 
        // Let's check how vendor_signup works.
    }

    private suspend fun syncProductToBackend(product: Product) {
         val user = userDao.getUserProfile().firstOrNull() ?: return
         // Priority: Use the actual backend userId. Fallback to phone hashCode for legacy.
         val ownerId = user.userId?.toIntOrNull() ?: user.phoneNumber.hashCode()
         
         try {
             val request = SaveProductRequest(
                 ownerId = ownerId,
                 productId = product.id,
                 name = product.name,
                 category = product.category,
                 price = product.price,
                 isAvailable = if (product.inStock) 1 else 0,
                 imageUrl = product.imageUri
             )
             val response = backendApiService.saveProduct(request)
             if (response.isSuccessful) {
                 Log.d("ProductViewModel", "Synced product successfully")
             } else {
                 Log.e("ProductViewModel", "Failed to sync: ${response.errorBody()?.string()}")
             }
         } catch (e: Exception) {
             Log.e("ProductViewModel", "Network error syncing product", e)
         }
    }

    private suspend fun deleteProductFromBackend(product: Product) {
         val user = userDao.getUserProfile().firstOrNull() ?: return
         val ownerId = user.userId?.toIntOrNull() ?: user.phoneNumber.hashCode()
         
         try {
             val request = DeleteProductRequest(
                 ownerId = ownerId,
                 name = product.name
             )
             val response = backendApiService.deleteProduct(request)
             if (response.isSuccessful) {
                 Log.d("ProductViewModel", "Deleted product from backend successfully")
             }
         } catch (e: Exception) {
             Log.e("ProductViewModel", "Network error deleting product", e)
         }
    }

    fun addProduct(product: Product) {
        viewModelScope.launch {
            productDao.insertProduct(product)
            syncProductToBackend(product)
        }
    }

    fun updateProduct(updatedProduct: Product) {
        viewModelScope.launch {
            productDao.updateProduct(updatedProduct)
            syncProductToBackend(updatedProduct)
        }
    }

    fun removeProduct(product: Product) {
        viewModelScope.launch {
            productDao.deleteProduct(product)
            deleteProductFromBackend(product)
        }
    }
}

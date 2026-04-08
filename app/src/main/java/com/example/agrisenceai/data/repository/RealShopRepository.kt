package com.example.agrisenceai.data.repository

import android.util.Log
import com.example.agrisenceai.data.model.Shop
import com.example.agrisenceai.data.network.BackendApiService
import com.example.agrisenceai.data.network.OverpassApiService
import com.example.agrisenceai.data.network.VendorSignupRequest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.*

private const val TAG = "RealShopRepository"

@Singleton
class RealShopRepository @Inject constructor(
    private val apiService: BackendApiService,
    private val overpassApiService: OverpassApiService,
    private val userDao: com.example.agrisenceai.data.db.UserDao
) : ShopRepository {

    // Cache to avoid excessive Overpass API calls (fair-use policy)
    private var cachedShops: List<Shop> = emptyList()
    private var cacheLatLon: Pair<Double, Double>? = null

    override fun getShops(query: String, village: String?): Flow<List<Shop>> = flow {
        // Filter from cached nearby shops
        val filtered = cachedShops.filter { shop ->
            val matchesQuery = query.isBlank() ||
                    shop.name.contains(query, ignoreCase = true) ||
                    shop.location.contains(query, ignoreCase = true) ||
                    shop.address.contains(query, ignoreCase = true)
            val matchesVillage = village == null || village == "Filter by Village" ||
                    shop.village.contains(village, ignoreCase = true)
            matchesQuery && matchesVillage
        }
        emit(filtered)
    }

    override fun getVillages(): Flow<List<String>> = flow {
        val villages = cachedShops.map { it.village }.filter { it.isNotBlank() }.distinct().sorted()
        emit(villages)
    }

    override fun getShopById(shopId: String): Flow<Shop?> = flow {
        val cachedShop = cachedShops.find { it.id == shopId }
        if (cachedShop == null) {
            emit(null)
            return@flow
        }

        // If it's a registered vendor, fetch their actual products
        if (shopId.startsWith("vendor_")) {
            try {
                val ownerIdStr = shopId.removePrefix("vendor_")
                val ownerId = ownerIdStr.toIntOrNull()
                
                if (ownerId != null) {
                    val response = apiService.getVendorProducts(ownerId)
                    if (response.isSuccessful && response.body()?.status == "success") {
                        val backendProducts = response.body()?.products ?: emptyList()
                        
                        val mappedProducts = backendProducts.map { bp ->
                            com.example.agrisenceai.data.model.Product(
                                id = "prod_${bp.id}",
                                name = bp.name,
                                category = bp.category,
                                price = bp.price,
                                inStock = bp.isAvailable == 1,
                                imageUri = bp.imageUrl
                            )
                        }
                        
                        val updatedShop = cachedShop.copy(products = mappedProducts)
                        emit(updatedShop)
                        return@flow
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error fetching products for shop $shopId", e)
            }
        }

        // Emit the default cached shop (with no products for OSM shops or on error)
        emit(cachedShop)
    }

    override suspend fun registerShop(
        name: String,
        ownerName: String,
        phone: String,
        state: String,
        district: String,
        village: String,
        password: String
    ): Result<String> {
        return try {
            val request = VendorSignupRequest(
                shopName = name,
                fullName = ownerName,
                phoneNumber = phone,
                password = password,
                state = state,
                district = district,
                village = village,
                address = village,
                licenseImage = ""
            )

            Log.d(TAG, "Calling vendor_signup.php for $name")
            val response = apiService.vendorSignup(request)

            if (response.isSuccessful) {
                val body = response.body()
                if (body?.status == "success") {
                    // Persist locally after successful backend signup
                    userDao.clearUser()
                    val newUser = com.example.agrisenceai.data.model.UserProfile(
                        phoneNumber = phone,
                        name = ownerName,
                        role = "Vendor",
                        state = state,
                        district = district,
                        village = village,
                        password = password,
                        shopName = name,
                        isShopActive = true
                    )
                    userDao.insertUser(newUser)
                    Result.success(body.message)
                } else {
                    Result.failure(Exception(body?.message ?: "Registration failed"))
                }
            } else {
                Result.failure(Exception("Server error: ${response.code()}"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error registering shop", e)
            Result.failure(e)
        }
    }

    /**
     * Fetch nearby agricultural shops from both:
     * 1. Our custom backend (registered vendors in the same district/state)
     * 2. OpenStreetMap Overpass API (real-world map data within radius)
     */
    override suspend fun getNearbyShops(
        lat: Double, 
        lon: Double, 
        district: String, 
        state: String, 
        radiusKm: Int
    ): List<Shop> {
        // Return cache if same location and district was already queried
        if (cacheLatLon != null) {
            val (cLat, cLon) = cacheLatLon!!
            if (abs(cLat - lat) < 0.01 && abs(cLon - lon) < 0.01 && cachedShops.isNotEmpty()) {
                Log.d(TAG, "Returning ${cachedShops.size} cached shops")
                return cachedShops
            }
        }

        val allNearbyShops = mutableListOf<Shop>()

        // 1. Fetch from our backend (Registered Vendors)
        try {
            Log.d(TAG, "Fetching registered vendors for district: $district, state: $state")
            val backendResponse = apiService.getNearbyShops(district, state)
            if (backendResponse.isSuccessful) {
                val body = backendResponse.body()
                if (body?.status == "success") {
                    val mappedShops = body.shops.map { s ->
                        // Ensure ID is prefixed with vendor_ if it's from our DB
                        if (!s.id.startsWith("vendor_") && !s.id.startsWith("osm_")) {
                            s.copy(id = "vendor_${s.id}")
                        } else {
                            s
                        }
                    }
                    allNearbyShops.addAll(mappedShops)
                    Log.d(TAG, "Found ${mappedShops.size} registered vendors")
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching registered vendors", e)
        }

        // 2. Fetch from OpenStreetMap (Map Data)
        try {
            val radiusMeters = radiusKm * 1000
            val query = buildOverpassQuery(lat, lon, radiusMeters)
            Log.d(TAG, "Querying Overpass API: radius=${radiusKm}km, center=($lat, $lon)")

            val response = overpassApiService.query(query)
            Log.d(TAG, "Overpass API returned ${response.elements.size} elements")

            val osmShops = response.elements
                .filter { element ->
                    val tags = element.tags
                    tags != null && (tags.name != null || tags.nameEn != null || tags.operator != null)
                }
                .mapNotNull { element ->
                    val elemLat = element.getLatitude() ?: return@mapNotNull null
                    val elemLon = element.getLongitude() ?: return@mapNotNull null
                    val tags = element.tags ?: return@mapNotNull null

                    val distanceKm = haversineDistance(lat, lon, elemLat, elemLon)
                    val displayAddress = tags.getDisplayAddress()
                    val shopType = getShopTypeLabel(tags.shop, tags.amenity)

                    Shop(
                        id = "osm_${element.id}",
                        name = tags.getDisplayName(),
                        location = String.format("%.1f km away", distanceKm),
                        phone = tags.getDisplayPhone(),
                        productsAvailable = shopType,
                        village = tags.addrCity ?: tags.addrDistrict ?: "",
                        district = tags.addrDistrict ?: "",
                        state = tags.addrState ?: "",
                        ownerName = tags.operator ?: "",
                        address = if (displayAddress.isNotBlank()) displayAddress else String.format("%.4f, %.4f", elemLat, elemLon),
                        imageUri = null,
                        products = emptyList(),
                        isActive = true
                    )
                }
                .sortedBy { shop ->
                    shop.location.replace(" km away", "").toDoubleOrNull() ?: 999.0
                }

            allNearbyShops.addAll(osmShops)
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching nearby shops from Overpass API", e)
        }

        // Update cache
        cachedShops = allNearbyShops
        cacheLatLon = Pair(lat, lon)

        return allNearbyShops
    }

    /**
     * Build the Overpass QL query to search for agricultural shops.
     * Searches for multiple shop/amenity types that are relevant to farming.
     */
    private fun buildOverpassQuery(lat: Double, lon: Double, radiusMeters: Int): String {
        return """
            [out:json][timeout:25];
            (
              // Agricultural supply shops
              node["shop"="agrarian"](around:$radiusMeters,$lat,$lon);
              way["shop"="agrarian"](around:$radiusMeters,$lat,$lon);
              node["shop"="farm"](around:$radiusMeters,$lat,$lon);
              way["shop"="farm"](around:$radiusMeters,$lat,$lon);
              node["shop"="garden"](around:$radiusMeters,$lat,$lon);
              way["shop"="garden"](around:$radiusMeters,$lat,$lon);
              
              // Hardware / DIY stores that may sell farming tools
              node["shop"="doityourself"](around:$radiusMeters,$lat,$lon);
              way["shop"="doityourself"](around:$radiusMeters,$lat,$lon);
              
              // Marketplaces
              node["amenity"="marketplace"](around:$radiusMeters,$lat,$lon);
              way["amenity"="marketplace"](around:$radiusMeters,$lat,$lon);
              
              // Name-based search for Indian agri shops
              node["shop"]["name"~"(?i)(agri|seed|fertilizer|fertiliser|pesticide|farm|krishi|kisan|beej|khad|nursery|manure|urea)"](around:$radiusMeters,$lat,$lon);
              way["shop"]["name"~"(?i)(agri|seed|fertilizer|fertiliser|pesticide|farm|krishi|kisan|beej|khad|nursery|manure|urea)"](around:$radiusMeters,$lat,$lon);
              node["name"~"(?i)(agri|seed|fertilizer|fertiliser|pesticide|farm supply|krishi|kisan|beej|khad)"](around:$radiusMeters,$lat,$lon);
              way["name"~"(?i)(agri|seed|fertilizer|fertiliser|pesticide|farm supply|krishi|kisan|beej|khad)"](around:$radiusMeters,$lat,$lon);
            );
            out center;
        """.trimIndent()
    }

    /**
     * Calculate distance between two GPS coordinates using the Haversine formula.
     * @return Distance in kilometers
     */
    private fun haversineDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0 // Earth's radius in km
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLon / 2).pow(2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return r * c
    }

    /**
     * Get a user-friendly label for the shop type based on OSM tags.
     */
    private fun getShopTypeLabel(shopTag: String?, amenityTag: String?): String {
        return when {
            shopTag == "agrarian" -> "🌾 Agricultural Supply"
            shopTag == "farm" -> "🚜 Farm Shop"
            shopTag == "garden" -> "🌱 Garden & Nursery"
            shopTag == "doityourself" -> "🔧 Hardware & Tools"
            amenityTag == "marketplace" -> "🏪 Marketplace"
            else -> "🌿 Agricultural Shop"
        }
    }
}

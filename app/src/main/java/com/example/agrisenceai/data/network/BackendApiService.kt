package com.example.agrisenceai.data.network

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface BackendApiService {

    // ── Scan ────────────────────────────────────────────────────────────────
    @POST("agrisenseai-backend-main/save_scan.php")
    suspend fun saveScan(@Body scanRequest: ScanRequest): Response<BackendResponse>

    // ── Auth ─────────────────────────────────────────────────────────────────
    @POST("agrisenseai-backend-main/farmer_signup.php")
    suspend fun farmerSignup(@Body request: SignupRequest): Response<BackendResponse>

    @POST("agrisenseai-backend-main/farmer_login.php")

    suspend fun farmerLogin(@Body request: LoginRequest): Response<LoginResponse>

    @POST("agrisenseai-backend-main/vendor_signup.php")
    suspend fun vendorSignup(@Body request: VendorSignupRequest): Response<BackendResponse>

    @POST("agrisenseai-backend-main/vendor_login.php")
    suspend fun vendorLogin(@Body request: LoginRequest): Response<LoginResponse>

    @retrofit2.http.GET("agrisenseai-backend-main/get_nearby_shops.php")
    suspend fun getNearbyShops(
        @retrofit2.http.Query("state") state: String? = null,
        @retrofit2.http.Query("district") district: String? = null,
        @retrofit2.http.Query("village") village: String? = null
    ): Response<ShopListResponse>

    @retrofit2.http.GET("agrisenseai-backend-main/get_vendor_products.php")
    suspend fun getVendorProducts(
        @retrofit2.http.Query("owner_id") ownerId: Int
    ): Response<BackendProductListResponse>
    @POST("agrisenseai-backend-main/save_product.php")
    suspend fun saveProduct(@Body request: SaveProductRequest): Response<BackendResponse>

    @POST("agrisenseai-backend-main/delete_product.php")
    suspend fun deleteProduct(@Body request: DeleteProductRequest): Response<BackendResponse>

    @POST("agrisenseai-backend-main/delete_account.php")
    suspend fun deleteAccount(@Body request: DeleteAccountRequest): Response<BackendResponse>
}



@JsonClass(generateAdapter = true)
data class ShopListResponse(
    @Json(name = "status") val status: String = "error",
    @Json(name = "message") val message: String = "",
    @Json(name = "shops") val shops: List<com.example.agrisenceai.data.model.Shop> = emptyList()
)

@JsonClass(generateAdapter = true)
data class BackendProductListResponse(
    @Json(name = "status") val status: String = "error",
    @Json(name = "message") val message: String? = null,
    @Json(name = "products") val products: List<BackendProduct> = emptyList()
)

@JsonClass(generateAdapter = true)
data class BackendProduct(
    @Json(name = "id") val id: Int,
    @Json(name = "shop_id") val shopId: Int,
    @Json(name = "name") val name: String,
    @Json(name = "category") val category: String,
    @Json(name = "price") val price: String,
    @Json(name = "is_available") val isAvailable: Int = 1,
    @Json(name = "image_url") val imageUrl: String? = null
)

// ─── Request / Response models ────────────────────────────────────────────────

@JsonClass(generateAdapter = true)
data class ScanRequest(
    @Json(name = "user_id")    val userId:      String,
    @Json(name = "plant_name") val plantName:   String,
    @Json(name = "disease_name") val diseaseName: String,
    @Json(name = "confidence") val confidence:  Float,
    @Json(name = "description") val description: String,
    @Json(name = "cure")       val cure:        String,
    @Json(name = "image_url")  val imageUrl:    String
)

@JsonClass(generateAdapter = true)
data class SignupRequest(
    @Json(name = "full_name")     val fullName:    String,
    @Json(name = "phone_number")  val phoneNumber: String,
    @Json(name = "password")      val password:    String,
    @Json(name = "state")         val state:       String,
    @Json(name = "district")      val district:    String,
    @Json(name = "village")       val village:     String
)

@JsonClass(generateAdapter = true)
data class VendorSignupRequest(
    @Json(name = "shop_name")     val shopName:    String,
    @Json(name = "full_name")     val fullName:    String,
    @Json(name = "phone_number")  val phoneNumber: String,
    @Json(name = "password")      val password:    String,
    @Json(name = "state")         val state:       String,
    @Json(name = "district")      val district:    String,
    @Json(name = "village")       val village:     String,
    @Json(name = "address")       val address:     String = "",
    @Json(name = "license_image") val licenseImage: String = ""
)

@JsonClass(generateAdapter = true)
data class LoginRequest(
    @Json(name = "phone_number") val phoneNumber: String,
    @Json(name = "password")     val password:    String
)

@JsonClass(generateAdapter = true)
data class SaveProductRequest(
    @Json(name = "owner_id") val ownerId: Int,
    @Json(name = "product_id") val productId: String,
    @Json(name = "name") val name: String,
    @Json(name = "category") val category: String,
    @Json(name = "price") val price: String,
    @Json(name = "is_available") val isAvailable: Int,
    @Json(name = "image_url") val imageUrl: String? = null
)

@JsonClass(generateAdapter = true)
data class DeleteProductRequest(
    @Json(name = "owner_id") val ownerId: Int,
    @Json(name = "name") val name: String
)

@JsonClass(generateAdapter = true)
data class DeleteAccountRequest(
    @Json(name = "user_id") val userId: String,
    @Json(name = "role") val role: String
)


@JsonClass(generateAdapter = true)
data class BackendResponse(
    @Json(name = "status")  val status:  String = "error",
    @Json(name = "message") val message: String = "",
    @Json(name = "user_id") val userId:  String? = null,
    @Json(name = "name")    val name:    String? = null
)

@JsonClass(generateAdapter = true)
data class LoginResponse(
    @Json(name = "status")  val status:  String = "error",
    @Json(name = "message") val message: String = "",
    @Json(name = "user_id") val userId:  String? = null,
    @Json(name = "name")    val name:    String? = null
)

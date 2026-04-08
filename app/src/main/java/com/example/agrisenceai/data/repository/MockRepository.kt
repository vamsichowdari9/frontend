package com.example.agrisenceai.data.repository

import com.example.agrisenceai.data.model.Disease
import com.example.agrisenceai.data.model.Weather
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MockWeatherRepository @Inject constructor() : WeatherRepository {
    override suspend fun getWeather(location: String): Weather {
        delay(500) // Simulate network
        return Weather(
            temperature = "28°C",
            condition = "Sunny",
            location = "Chennai, Tamil Nadu",
            humidity = "65%",
            windSpeed = "12 km/h",
            iconRes = 0, // Will handle icon in UI
            weatherCode = 0 // Clear/Sunny
        )
    }
}

@Singleton
class MockDiseaseRepository @Inject constructor() : DiseaseRepository {
    private val _history = MutableStateFlow<List<Disease>>(
        listOf(
            Disease(
                id = "1",
                name = "Tomato Early Blight",
                confidence = 0.95f,
                description = "Early blight is a common tomato disease caused by the fungus Alternaria solani.",
                symptoms = "Circular dark spots with concentric rings on older leaves. Leaves may turn yellow and fall off.",
                causes = "Warm temperatures and high humidity/moisture. Poor air circulation around plants.",
                cure = listOf("Remove infected leaves", "Avoid overhead watering"),
                pesticides = listOf("Chlorothalonil", "Copper-based fungicides"),
                fertilizers = listOf("Balanced 10-10-10 fertilizer", "Calcium supplements"),
                plantName = "Tomato",
                severity = "Medium",
                date = "2023-10-15",
                imageUrl = "file:///android_asset/tomato_blight.png"
            ),
            Disease(
                id = "2",
                name = "Healthy Plant",
                confidence = 0.99f,
                description = "Your plant looks healthy!",
                symptoms = "Green, vibrant leaves with no visible spots or discoloration.",
                causes = "Proper care, balanced nutrients, and ideal environmental conditions.",
                cure = listOf("Keep up the current care routine"),
                pesticides = emptyList(),
                fertilizers = listOf("Regular organic compost", "Monthly NPK application"),
                plantName = "Tomato",
                severity = "Low",
                date = "2023-10-10",
                imageUrl = "file:///android_asset/healthy_plant.png"
            )
        )
    )

    override suspend fun scanDisease(imageUri: String): com.example.agrisenceai.data.model.ScanResult {
        delay(1000) // Simulate processing
        
        // Simulate plant detection logic
        // In a real app, this would use ML model to detect if image contains a plant
        // For demo purposes, we'll randomly simulate non-plant detection
        // You can customize this logic based on image analysis
        
        val isPlant = isPlantImage(imageUri)
        
        return if (isPlant) {
            val variations = listOf(
                Disease(
                    id = System.currentTimeMillis().toString(),
                    name = "Tomato Early Blight", 
                    confidence = 0.92f,
                    description = "Early blight is a common tomato disease caused by the fungus Alternaria solani.",
                    symptoms = "Circular dark spots with concentric rings on older leaves.",
                    causes = "Warm temperatures and high humidity.",
                    cure = listOf("Remove infected leaves", "Avoid overhead watering"),
                    pesticides = listOf("Chlorothalonil", "Copper fungicides"),
                    fertilizers = listOf("Balanced NPK fertilizer"),
                    plantName = "Tomato",
                    severity = "Medium",
                    date = "2024-01-08",
                    imageUrl = imageUri
                ),
                Disease(
                    id = System.currentTimeMillis().toString(),
                    name = "Rice Blast", 
                    confidence = 0.89f,
                    description = "Blast is one of the most destructive diseases of rice worldwide.",
                    symptoms = "Spindle-shaped spots on leaves, gray centers with brown borders.",
                    causes = "Fungus Magnaporthe oryzae, high nitrogen levels and humidity.",
                    cure = listOf("Use resistant varieties", "Drain fields periodically"),
                    pesticides = listOf("Tricyclazole", "Azoxystrobin"),
                    fertilizers = listOf("Silicon-based fertilizers", "Reduced Nitrogen"),
                    plantName = "Rice",
                    severity = "High",
                    date = "2024-01-08",
                    imageUrl = imageUri
                ),
                Disease(
                    id = System.currentTimeMillis().toString(),
                    name = "Healthy Leaf", 
                    confidence = 0.98f,
                    description = "The plant appears to be in excellent health.",
                    symptoms = "None. Leaves are green and glossy.",
                    causes = "Optimal sunlight and proper irrigation.",
                    cure = listOf("Continue regular monitoring"),
                    pesticides = emptyList(),
                    fertilizers = listOf("Organic manure"),
                    plantName = "Various",
                    severity = "Low",
                    date = "2024-01-08",
                    imageUrl = imageUri
                )
            )
            
            val disease = variations.random()
            com.example.agrisenceai.data.model.ScanResult.Success(disease)
        } else {
            com.example.agrisenceai.data.model.ScanResult.NotAPlant("This does not appear to be a plant. Please scan a clear image of a plant leaf or stem.")
        }
    }
    
    
    // Simulated plant detection logic
    // In production, this would use an ML model
    private fun isPlantImage(imageUri: String): Boolean {
        // TEMPORARY TESTING LOGIC:
        // This simulates plant detection by randomly returning false 30% of the time
        // This allows you to test the "Not a Plant" flow
        
        val fileName = imageUri.substringAfterLast("/").lowercase()
        
        // Method 1: Check for specific keywords in filename
        // If filename contains these words, treat as non-plant
        if (fileName.contains("notplant") || 
            fileName.contains("error") ||
            fileName.contains("person") ||
            fileName.contains("car") ||
            fileName.contains("building") ||
            fileName.contains("object")) {
            return false
        }
        
        // Method 2: Random simulation for testing (30% chance of non-plant)
        // Comment this out if you want to test with specific filenames only
        val random = kotlin.random.Random.nextInt(100)
        if (random < 30) {
            return false // 30% chance it's not a plant
        }
        
        // Method 3: For production, replace above with actual ML model:
        // return plantDetectionModel.predict(imageUri)
        
        return true // Default: assume it's a plant
    }

    override fun getHistory(): Flow<List<Disease>> = _history.asStateFlow()
    
    override fun getDiseaseById(id: String): Flow<Disease?> {
        val disease = _history.value.find { it.id == id }
        return MutableStateFlow(disease).asStateFlow()
    }

    override suspend fun addDisease(disease: Disease) {
        val currentList = _history.value.toMutableList()
        // Ensure each disease type (name) appears only once by removing existing ones
        currentList.removeAll { it.name == disease.name }
        currentList.add(0, disease) // Add to top
        _history.emit(currentList)
    }

    override suspend fun clearHistory() {
        _history.emit(emptyList())
    }
}

@Singleton
class MockUserProfileRepository @Inject constructor(
    private val userDao: com.example.agrisenceai.data.db.UserDao
) : UserProfileRepository {
    private val _profilePictureUri = MutableStateFlow<String?>(null)

    // Using Flow from Room directly, defaulting to "Rajesh" if empty (for first launch)
    override fun getUserProfile(): Flow<com.example.agrisenceai.data.model.UserProfile> {
        return userDao.getUserProfile().map { it ?: com.example.agrisenceai.data.model.UserProfile() }
    }

    override fun getProfilePicture(): Flow<String?> = _profilePictureUri.asStateFlow()

    override suspend fun updateProfilePicture(uri: String) {
        _profilePictureUri.value = uri
    }

    override suspend fun updateUserProfile(profile: com.example.agrisenceai.data.model.UserProfile) {
        userDao.insertUser(profile)
    }
}

@Singleton
class MockShopRepository @Inject constructor(
    private val userDao: com.example.agrisenceai.data.db.UserDao
) : ShopRepository {
    private val allShops = listOf(
        com.example.agrisenceai.data.model.Shop(
            id = "1",
            name = "Agrijunction One Stop Shop",
            location = "Rampur",
            phone = "+91 98765 43210",
            productsAvailable = "2 Products Available",
            village = "Rampur",
            ownerName = "Rajesh Kumar",
            address = "Main Market, Village Rampur",
            imageUri = "file:///android_asset/shop_image_0.png",
            products = listOf(
                com.example.agrisenceai.data.model.Product("p1", "Neem Oil", "Pesticide", "₹250", true, "file:///android_asset/neem_oil.png"),
                com.example.agrisenceai.data.model.Product("p2", "Urea", "Fertilizer", "₹400", true, "file:///android_asset/urea.png")
            )
        ),
        com.example.agrisenceai.data.model.Shop(
            id = "2",
            name = "Farmer Agri Shop",
            location = "District Center",
            phone = "+91 98765 12345",
            productsAvailable = "3 Products Available",
            village = "District Center",
            ownerName = "Amit Singh",
            address = "Shop No. 12, District Center",
            imageUri = "file:///android_asset/shop_image_1.png",
            products = listOf(
                com.example.agrisenceai.data.model.Product("p3", "DAP Fertilizer", "Fertilizer", "₹1200", true, "file:///android_asset/dap.png"),
                com.example.agrisenceai.data.model.Product("p4", "Pesticide Spray", "Pesticide", "₹550", true, "file:///android_asset/pesticide_spray.png"),
                com.example.agrisenceai.data.model.Product("p5", "Seeds - Wheat", "Seeds", "₹800", true, null)
            )
        ),
        com.example.agrisenceai.data.model.Shop(
            id = "3",
            name = "AgriMart",
            location = "Kishanpur",
            phone = "+91 98765 67890",
            productsAvailable = "1 Products Available",
            village = "Kishanpur",
            ownerName = "Suresh Patel",
            address = "Near Bus Stand, Kishanpur",
            imageUri = "file:///android_asset/shop_image_2.png",
            products = listOf(
                com.example.agrisenceai.data.model.Product("p6", "Hybrid Tomato Seeds", "Seeds", "₹150", true)
            )
        ),
        com.example.agrisenceai.data.model.Shop(
            id = "4",
            name = "KISCO AGRO SHOP",
            location = "Rampur",
            phone = "+91 98765 11223",
            productsAvailable = "3 Products Available",
            village = "Rampur",
            ownerName = "Vikram Singh",
            address = "Old Market, Rampur",
            imageUri = "file:///android_asset/shop_image_3.png",
            products = listOf(
                com.example.agrisenceai.data.model.Product("p7", "Zinc Sulphate", "Fertilizer", "₹300", true),
                com.example.agrisenceai.data.model.Product("p8", "Potash", "Fertilizer", "₹900", true),
                com.example.agrisenceai.data.model.Product("p9", "Bio-Pesticide", "Pesticide", "₹450", true)
            )
        ),
        com.example.agrisenceai.data.model.Shop(
            id = "5",
            name = "Modern Agri Hub",
            location = "Kishanpur",
            phone = "+91 98555 12345",
            productsAvailable = "5 Products Available",
            village = "Kishanpur",
            ownerName = "Deepak Verma",
            address = "Main Chowk, Kishanpur",
            imageUri = "file:///C:/Users/nithi/.gemini/antigravity/brain/e7dcf17c-8ae0-47e9-baf5-8da06d6be806/farmer_supply_shop_1767846904883.png",
            products = emptyList()
        )
    )

    override fun getShops(query: String, village: String?): Flow<List<com.example.agrisenceai.data.model.Shop>> {
        val filteredList = allShops.filter { shop ->
            val matchesQuery = shop.name.contains(query, ignoreCase = true) || 
                               shop.location.contains(query, ignoreCase = true)
            val matchesVillage = village == null || village == "Filter by Village" || shop.village == village
            matchesQuery && matchesVillage
        }
        return MutableStateFlow(filteredList).asStateFlow()
    }

    override fun getVillages(): Flow<List<String>> {
        val villages = allShops.map { it.village }.distinct().sorted()
        return MutableStateFlow(villages).asStateFlow()
    }

    override fun getShopById(shopId: String): Flow<com.example.agrisenceai.data.model.Shop?> {
        val shop = allShops.find { it.id == shopId }
        return MutableStateFlow(shop).asStateFlow()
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
        delay(1000) // Simulate network
        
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
            shopImageUri = null,
            isShopActive = true
        )
        userDao.insertUser(newUser)
        
        return Result.success("Shop registered successfully")
    }

    override suspend fun getNearbyShops(
        lat: Double, 
        lon: Double, 
        district: String, 
        state: String, 
        radiusKm: Int
    ): List<com.example.agrisenceai.data.model.Shop> {
        delay(500)
        return allShops
    }
}

@Singleton
class MockAuthRepository @Inject constructor(
    @dagger.hilt.android.qualifiers.ApplicationContext private val context: android.content.Context,
    private val userDao: com.example.agrisenceai.data.db.UserDao
) : AuthRepository {
    override suspend fun signup(
        fullName: String,
        phoneNumber: String,
        role: String,
        state: String,
        district: String,
        village: String,
        password: String
    ): Result<String> {
        delay(1000) // Simulate network
        
        // Ensure single user session by clearing old data
        userDao.clearUser()

        // Save user to local DB
        val newUser = com.example.agrisenceai.data.model.UserProfile(
            phoneNumber = phoneNumber,
            name = fullName,
            role = role,
            state = state,
            district = district,
            village = village,
            password = password // Save the password
        )
        userDao.insertUser(newUser)
        
        return Result.success("User registered successfully")
    }

    override suspend fun login(phoneNumber: String, password: String, role: String): Result<String> {
        delay(1000) // Simulate network
        
        // Verify user exists in local DB
        val existingUser = userDao.getUserByPhone(phoneNumber)
        
        return if (existingUser != null) {
            // Check if password matches
            if (existingUser.password == password) {
                Result.success("Login successful")
            } else {
                Result.failure(Exception("Incorrect password"))
            }
        } else {
            // Fallback for demo using default creds if not signed up
            if (phoneNumber == "9876543210" && password == "password123") {
                 Result.success("Login successful (Demo)")
            } else {
                 Result.failure(Exception("User not found or incorrect credentials."))
            }
        }
    }

    override suspend fun sendResetLink(phoneNumber: String): Result<String> {
        delay(1000) // Simulate network
        return if (phoneNumber.length == 10) {
            try {
                val smsManager: android.telephony.SmsManager = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
                    context.getSystemService(android.telephony.SmsManager::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    android.telephony.SmsManager.getDefault()
                }
                
                val resetLink = "https://agrisenceai.com/reset?phone=$phoneNumber"
                val message = "AgriSenceAI: Your password reset link is $resetLink. This link will expire in 10 minutes."
                
                smsManager.sendTextMessage(phoneNumber, null, message, null, null)
                Result.success("Reset link sent via SMS to $phoneNumber")
            } catch (e: Exception) {
                Result.failure(Exception("Failed to send SMS: ${e.message}"))
            }
        } else {
            Result.failure(Exception("Invalid phone number"))
        }
    }

    override suspend fun changePassword(phoneNumber: String, currentPassword: String, newPassword: String): Result<String> {
        delay(1000) // Simulate network
        
        val user = userDao.getUserByPhone(phoneNumber)
        
        return if (user != null) {
            if (user.password == currentPassword) {
                // Update password
                val updatedUser = user.copy(password = newPassword)
                userDao.insertUser(updatedUser)
                Result.success("Password changed successfully")
            } else {
                Result.failure(Exception("Incorrect current password"))
            }
        } else {
             Result.failure(Exception("User not found"))
        }
    }

    override suspend fun deleteAccount(userId: String, role: String): Result<String> {
        delay(1000)
        userDao.clearUser()
        return Result.success("Account deleted successfully")
    }
}

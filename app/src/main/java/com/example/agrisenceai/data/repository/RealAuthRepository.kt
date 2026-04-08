package com.example.agrisenceai.data.repository

import android.util.Log
import com.example.agrisenceai.data.db.UserDao
import com.example.agrisenceai.data.model.UserProfile
import com.example.agrisenceai.data.network.BackendApiService
import com.example.agrisenceai.data.network.LoginRequest
import com.example.agrisenceai.data.network.SignupRequest
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "RealAuthRepository"

@Singleton
class RealAuthRepository @Inject constructor(
    private val backendApiService: BackendApiService,
    private val userDao: UserDao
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
        return try {
            val request = SignupRequest(
                fullName    = fullName,
                phoneNumber = phoneNumber,
                password    = password,
                state       = state,
                district    = district,
                village     = village
            )
            Log.d(TAG, "Calling farmer_signup.php with phone=$phoneNumber")
            val response = backendApiService.farmerSignup(request)

            if (response.isSuccessful) {
                val body = response.body()
                Log.d(TAG, "Response body: $body")
                if (body?.status == "success") {
                    // Also save locally for offline access
                    userDao.clearUser()
                    userDao.insertUser(
                        UserProfile(
                            phoneNumber = phoneNumber,
                            userId      = body.userId, // Save backend ID
                            name        = body.name ?: fullName,
                            role        = role,
                            state       = state,
                            district    = district,
                            village     = village,
                            password    = password
                        )
                    )
                    Result.success(body.message)
                } else {
                    Result.failure(Exception(body?.message ?: "Registration failed"))
                }
            } else {
                val errorBody = response.errorBody()?.string()
                Log.e(TAG, "HTTP error ${response.code()}: $errorBody")
                Result.failure(Exception("Server error (${response.code()}): $errorBody"))
            }
        } catch (e: java.net.ConnectException) {
            Log.e(TAG, "Connection refused", e)
            Result.failure(Exception("Cannot connect to server. Make sure XAMPP is running and the IP address in NetworkModule is correct."))
        } catch (e: java.net.SocketTimeoutException) {
            Log.e(TAG, "Timeout", e)
            Result.failure(Exception("Connection timed out. Check your network and server."))
        } catch (e: Exception) {
            Log.e(TAG, "Unexpected error", e)
            Result.failure(Exception("Error: ${e.message}"))
        }
    }

    override suspend fun login(phoneNumber: String, password: String, role: String): Result<String> {
        return try {
            val request = LoginRequest(phoneNumber = phoneNumber, password = password)
            Log.d(TAG, "Calling ${role.lowercase()}_login.php with phone=$phoneNumber")
            
            val response = if (role == "Vendor") {
                backendApiService.vendorLogin(request)
            } else {
                backendApiService.farmerLogin(request)
            }

            if (response.isSuccessful) {
                val body = response.body()
                Log.d(TAG, "Login response: $body")
                if (body?.status == "success") {
                    // Update local session
                    userDao.clearUser()
                    userDao.insertUser(
                        com.example.agrisenceai.data.model.UserProfile(
                            phoneNumber = phoneNumber,
                            userId = body.userId, // Save backend ID
                            name = body.name ?: "",
                            role = role,
                            password = password 
                        )
                    )
                    Result.success(body.message)
                } else {
                    Result.failure(Exception(body?.message ?: "Login failed"))
                }
            } else {
                val errorBody = response.errorBody()?.string()
                Log.e(TAG, "HTTP error ${response.code()}: $errorBody")
                Result.failure(Exception("Server error (${response.code()}): $errorBody"))
            }
        } catch (e: java.net.ConnectException) {
            Log.e(TAG, "Connection refused", e)
            Result.failure(Exception("Cannot connect to server. Make sure XAMPP is running."))
        } catch (e: java.net.SocketTimeoutException) {
            Log.e(TAG, "Timeout", e)
            Result.failure(Exception("Connection timed out. Check your network and server."))
        } catch (e: Exception) {
            Log.e(TAG, "Unexpected error", e)
            Result.failure(Exception("Error: ${e.message}"))
        }
    }

    // ── Stub implementations (keep MockAuthRepository for these if needed) ──

    override suspend fun sendResetLink(phoneNumber: String): Result<String> {
        return Result.failure(Exception("Feature not yet implemented on server"))
    }

    override suspend fun changePassword(
        phoneNumber: String,
        currentPassword: String,
        newPassword: String
    ): Result<String> {
        return Result.failure(Exception("Feature not yet implemented on server"))
    }

    override suspend fun deleteAccount(userId: String, role: String): Result<String> {
        return try {
            val request = com.example.agrisenceai.data.network.DeleteAccountRequest(userId, role)
            val response = backendApiService.deleteAccount(request)
            
            if (response.isSuccessful && response.body()?.status == "success") {
                userDao.clearUser()
                Result.success("Account deleted successfully")
            } else {
                Result.failure(Exception(response.body()?.message ?: "Failed to delete account"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}


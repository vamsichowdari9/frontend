package com.example.agrisenceai.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.agrisenceai.data.model.UserProfile
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM user_profile LIMIT 1")
    fun getUserProfile(): Flow<UserProfile?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserProfile)
    
    @Query("DELETE FROM user_profile")
    suspend fun clearUser()

    @Query("SELECT * FROM user_profile WHERE phoneNumber = :phone")
    suspend fun getUserByPhone(phone: String): UserProfile?
}

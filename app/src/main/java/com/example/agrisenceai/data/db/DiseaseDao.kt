package com.example.agrisenceai.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.agrisenceai.data.model.Disease
import kotlinx.coroutines.flow.Flow

@Dao
interface DiseaseDao {
    @Query("SELECT * FROM disease_history ORDER BY date DESC")
    fun getAllDiseases(): Flow<List<Disease>>

    @Query("SELECT * FROM disease_history WHERE id = :id")
    fun getDiseaseById(id: String): Flow<Disease?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDisease(disease: Disease)

    @Query("DELETE FROM disease_history")
    suspend fun clearHistory()

    @Query("DELETE FROM disease_history WHERE name = :name")
    suspend fun deleteByName(name: String)
}

package com.example.agrisenceai.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.agrisenceai.data.model.Disease

@Database(entities = [Disease::class, com.example.agrisenceai.data.model.UserProfile::class, com.example.agrisenceai.data.model.Product::class], version = 6, exportSchema = false)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun diseaseDao(): DiseaseDao
    abstract fun userDao(): UserDao
    abstract fun productDao(): ProductDao
}

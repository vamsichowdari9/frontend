package com.example.agrisenceai.di

import com.example.agrisenceai.data.repository.DiseaseRepository
import com.example.agrisenceai.data.repository.TFLiteDiseaseRepository // Changed to TFLite
import com.example.agrisenceai.data.repository.MockDiseaseRepository
import com.example.agrisenceai.data.repository.OpenMeteoWeatherRepository // Changed
import com.example.agrisenceai.data.repository.WeatherRepository
import com.example.agrisenceai.data.repository.UserProfileRepository
import com.example.agrisenceai.data.repository.MockUserProfileRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AppModule {

    @Binds
    @Singleton
    abstract fun bindWeatherRepository(
        weatherRepository: com.example.agrisenceai.data.repository.OpenMeteoWeatherRepository
    ): com.example.agrisenceai.data.repository.WeatherRepository

    @Binds
    @Singleton
    abstract fun bindDiseaseRepository(
        diseaseRepository: com.example.agrisenceai.data.repository.TFLiteDiseaseRepository
    ): com.example.agrisenceai.data.repository.DiseaseRepository

    @Binds
    @Singleton
    abstract fun bindUserProfileRepository(
        userProfileRepository: com.example.agrisenceai.data.repository.MockUserProfileRepository
    ): com.example.agrisenceai.data.repository.UserProfileRepository

    @Binds
    @Singleton
    abstract fun bindShopRepository(
        shopRepository: com.example.agrisenceai.data.repository.RealShopRepository
    ): com.example.agrisenceai.data.repository.ShopRepository

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        authRepository: com.example.agrisenceai.data.repository.RealAuthRepository
    ): com.example.agrisenceai.data.repository.AuthRepository
}

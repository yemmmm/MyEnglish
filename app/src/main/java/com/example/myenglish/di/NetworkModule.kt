package com.example.myenglish.di

import com.example.myenglish.core.network.RetrofitClient
import com.example.myenglish.core.network.api.AuthApi
import com.example.myenglish.core.network.api.ProgressApi
import com.example.myenglish.core.network.api.WordsApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * 网络模块 - 提供Retrofit API实例
 */
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideAuthApi(): AuthApi {
        return RetrofitClient.createAuthApi()
    }

    @Provides
    @Singleton
    fun provideWordsApi(): WordsApi {
        return RetrofitClient.createWordsApi()
    }

    @Provides
    @Singleton
    fun provideProgressApi(): ProgressApi {
        return RetrofitClient.createProgressApi()
    }
}

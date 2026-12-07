package com.example.addgem.di

import com.example.addgem.data.local.SettingsDataStore
import com.example.addgem.data.remote.GeminiApiService
import com.example.addgem.data.repository.GeminiRepositoryImpl
import com.example.addgem.data.repository.SettingsRepositoryImpl
import com.example.addgem.domain.repository.GeminiRepository
import com.example.addgem.domain.repository.SettingsRepository
import com.example.addgem.domain.usecase.ProcessTextUseCase
import com.example.addgem.presentation.process.ProcessTextViewModel
import com.example.addgem.presentation.settings.SettingsViewModel
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

@OptIn(ExperimentalSerializationApi::class)
val appModule = module {

    single {
        Json {
            ignoreUnknownKeys = true
            encodeDefaults = true
            explicitNulls = false
        }
    }

    single {
        OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .build()
    }

    single {
        val contentType = "application/json; charset=UTF8".toMediaType()
        Retrofit.Builder()
            .baseUrl(GeminiApiService.BASE_URL)
            .client(get())
            .addConverterFactory(get<Json>().asConverterFactory(contentType))
            .build()
    }

    single<GeminiApiService> {
        get<Retrofit>().create(GeminiApiService::class.java)
    }

    single { SettingsDataStore(androidContext(), get()) }
    single<SettingsRepository> { SettingsRepositoryImpl(get()) }
    single<GeminiRepository> { GeminiRepositoryImpl(get(), get()) }

    factory { ProcessTextUseCase(get(), get()) }

    viewModel { SettingsViewModel(get()) }
    viewModel { ProcessTextViewModel(get(), get()) }
}
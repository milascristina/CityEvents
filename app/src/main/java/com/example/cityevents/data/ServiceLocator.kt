package com.example.cityevents.data

import android.content.Context
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ServiceLocator {
    private const val BASE_URL = "http://10.0.2.2:3000/" // Am scos /api/ de aici dacă e deja în interfață

    private var applicationContext: Context? = null

    // Folosim delegate-uri care depind de inițializare
    private val authDataStore: AuthDataStore by lazy {
        AuthDataStore(applicationContext ?: throw IllegalStateException("ServiceLocator nu a fost inițializat!"))
    }

    // Adăugăm un Logging Interceptor pentru a vedea erorile de rețea în Logcat
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            // 1. Pune loggingInterceptor PRIMUL pentru a vedea cererea brută
            .addInterceptor(loggingInterceptor)
            // 2. Pune AuthInterceptor AL DOILEA
            .addInterceptor(AuthInterceptor(authDataStore))
            .build()
    }

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    private val apiService: EventApiService by lazy {
        retrofit.create(EventApiService::class.java)
    }

    val repository: EventRepository by lazy {
        EventRepository(apiService, authDataStore)
    }

    fun init(context: Context) {
        if (applicationContext == null) {
            applicationContext = context.applicationContext
        }
    }
}
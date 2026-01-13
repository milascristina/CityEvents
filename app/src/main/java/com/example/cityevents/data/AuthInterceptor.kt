package com.example.cityevents.data

import com.example.cityevents.data.AuthDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(private val authDataStore: AuthDataStore) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()

        // 1. Verificăm dacă cererea este pentru login
        // Dacă URL-ul conține "login", nu adăugăm token-ul
        if (originalRequest.url.encodedPath.contains("login")) {
            return chain.proceed(originalRequest)
        }

        // 2. Pentru restul cererilor, obținem token-ul
        val token = runBlocking {
            authDataStore.authToken.first()
        }

        val requestBuilder = originalRequest.newBuilder()

        if (token != null) {
            requestBuilder.addHeader("Authorization", "Bearer $token")
        }

        return chain.proceed(requestBuilder.build())
    }
}
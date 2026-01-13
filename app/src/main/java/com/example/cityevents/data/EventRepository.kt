package com.example.cityevents.data

import com.example.cityevents.model.Event
import com.example.cityevents.model.UserCredentials
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class EventRepository(
    private val apiService: EventApiService,
    private val authDataStore: AuthDataStore
) {
    // Verifică dacă utilizatorul este autentificat verificând existența token-ului în DataStore
    val isAuthenticated: Flow<Boolean> = authDataStore.authToken.map { it != null }

    /**
     * Autentifică utilizatorul folosind serviciul REST și salvează token-ul JWT
     */
    suspend fun login(credentials: UserCredentials): Boolean {
        return try {
            val response = apiService.login(credentials)
            if (response.isSuccessful && response.body() != null) {
                // Salvăm token-ul primit de la serverul Node.js
                authDataStore.saveAuthToken(response.body()!!.token)
                true
            } else {
                false
            }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    /**
     * Aduce lista de evenimente de la server
     */
    suspend fun getEvents(): List<Event> {
        return try {
            val response = apiService.getEvents()
            if (response.isSuccessful) {
                response.body() ?: emptyList()
            } else {
                emptyList()
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    /**
     * Aduce un singur eveniment după ID
     */
    suspend fun getEventById(id: Int): Event? {
        return try {
            val response = apiService.getEvent(id)
            if (response.isSuccessful) response.body() else null
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Salvează modificările unui eveniment prin serviciul REST
     */
    suspend fun updateEvent(id: Int, event: Event): Boolean {
        return try {
            val response = apiService.updateEvent(id, event)
            response.isSuccessful
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Șterge token-ul la logout
     */
    suspend fun logout() {
        authDataStore.clearAuthToken()
    }
}
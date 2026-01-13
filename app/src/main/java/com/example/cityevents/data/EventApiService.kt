package com.example.cityevents.data

import com.example.cityevents.model.AuthResponse
import com.example.cityevents.model.Event
import com.example.cityevents.model.UserCredentials
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface EventApiService {
    // Autentificare - Nu necesită interceptor
    @POST("api/login")
    suspend fun login(@Body credentials: UserCredentials): Response<AuthResponse>
    // LIST (GET All)
    @GET("api/events") // Endpoint autentificat
    suspend fun getEvents(): Response<List<Event>>

    // DETAIL (GET Single)
    @GET("api/events/{id}") // Endpoint autentificat
    suspend fun getEvent(@Path("id") id: Int): Response<Event>

    // CREATE (POST)
    @POST("api/events") // Endpoint autentificat
    suspend fun createEvent(@Body event: Event): Response<Event>

    // UPDATE (PUT)
    @PUT("api/events/{id}") // Endpoint autentificat
    suspend fun updateEvent(@Path("id") id: Int, @Body event: Event): Response<Event>

    // DELETE
    @DELETE("api/events/{id}") // Endpoint autentificat
    suspend fun deleteEvent(@Path("id") id: Int): Response<Unit>
}
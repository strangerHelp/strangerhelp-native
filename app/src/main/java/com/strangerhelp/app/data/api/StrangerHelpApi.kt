package com.strangerhelp.app.data.api

import com.strangerhelp.app.data.model.*
import retrofit2.Response
import retrofit2.http.*

interface StrangerHelpApi {

    // Auth
    @POST("api/auth/login")
    suspend fun login(@Body body: Map<String, String>): Response<AuthResponse>

    @POST("api/auth/register")
    suspend fun register(@Body body: Map<String, String>): Response<AuthResponse>

    @GET("api/auth/me")
    suspend fun getMe(): Response<UserResponse>

    @POST("api/auth/logout")
    suspend fun logout(): Response<Map<String, Any>>

    // Tasks
    @GET("api/tasks")
    suspend fun getTasks(
        @Query("category") category: String? = null,
        @Query("mine") mine: String? = null,
        @Query("lat") lat: Double? = null,
        @Query("lng") lng: Double? = null,
        @Query("limit") limit: Int = 20,
    ): Response<List<Task>>

    @GET("api/tasks/{id}")
    suspend fun getTask(@Path("id") id: String): Response<Task>

    @PATCH("api/tasks/{id}")
    suspend fun claimTask(@Path("id") id: String, @Body body: Map<String, String>): Response<Map<String, Any>>

    @DELETE("api/tasks/{id}")
    suspend fun deleteTask(@Path("id") id: String): Response<Map<String, Any>>

    // Messages
    @GET("api/messages")
    suspend fun getConversations(): Response<List<Conversation>>

    @GET("api/messages/{id}")
    suspend fun getMessages(@Path("id") conversationId: String): Response<List<Message>>

    @POST("api/messages/{id}")
    suspend fun sendMessage(@Path("id") conversationId: String, @Body body: Map<String, String>): Response<Message>

    // Questions
    @GET("api/questions")
    suspend fun getQuestions(@Query("category") category: String? = null): Response<List<Question>>
}

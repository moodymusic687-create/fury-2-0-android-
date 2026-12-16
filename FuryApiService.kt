package com.fury.assistant.data.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import java.util.concurrent.TimeUnit

data class HealthResponse(
    val status: String,
    val model: String? = null,
    val timestamp: String? = null
)

data class ChatHistoryTurn(
    val role: String,
    val content: String
)

data class ChatRequest(
    val message: String,
    val mode: String = "AUTO",
    val memories: List<String> = emptyList(),
    val history: List<ChatHistoryTurn> = emptyList()
)

data class CitationItem(
    val title: String,
    val url: String
)

data class DeviceActionPayload(
    val type: String, // e.g. OPEN_APP, FLASHLIGHT_ON, FLASHLIGHT_OFF, SET_ALARM, OPEN_WIFI, OPEN_BLUETOOTH, PREPARE_CALL, PREPARE_SMS
    val target: String? = null,
    val hour: Int? = null,
    val minute: Int? = null
)

data class ChatResponse(
    val reply: String,
    val modeUsed: String = "GENERAL",
    val action: DeviceActionPayload? = null,
    val memoryCandidate: String? = null,
    val citations: List<CitationItem> = emptyList()
)

interface FuryApiService {
    @GET("/health")
    suspend fun checkHealth(): HealthResponse

    @POST("/api/chat")
    suspend fun sendChat(@Body request: ChatRequest): ChatResponse

    @POST("/api/research")
    suspend fun runResearch(@Body request: ChatRequest): ChatResponse
}

object FuryRetrofitFactory {
    fun create(baseUrl: String): FuryApiService {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        val client = OkHttpClient.Builder()
            .connectTimeout(35, TimeUnit.SECONDS)
            .readTimeout(45, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .addInterceptor(logging)
            .build()

        val normalizedUrl = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"
        return Retrofit.Builder()
            .baseUrl(normalizedUrl)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(FuryApiService::class.java)
    }
}

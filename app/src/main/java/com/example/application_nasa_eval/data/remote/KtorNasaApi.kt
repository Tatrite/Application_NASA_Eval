package com.example.application_nasa_eval.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.http.ContentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

object KtorNasaApi {
    private const val BASE_URL = "https://api.nasa.gov/planetary/apod"

    private val client = HttpClient {
        install(Logging) {
            logger = object : Logger {
                override fun log(message: String) {
                    println(message)
                }
            }
            level = LogLevel.INFO
        }
        install(ContentNegotiation) {
            json(Json { 
                ignoreUnknownKeys = true 
            }, contentType = ContentType.Any)
        }
        expectSuccess = true
    }

    suspend fun getApod(apiKey: String, date: String? = null): ApodEntity {
        return client.get(BASE_URL) {
            parameter("api_key", apiKey)
            parameter("thumbs", "True")
            if (date != null) {
                parameter("date", date)
            }
        }.body<ApodEntity>()
    }
}

@Serializable
data class ApodEntity(
    val date: String,
    val explanation: String,
    @SerialName("hdurl") val hdUrl: String? = null,
    @SerialName("media_type") val mediaType: String,
    val title: String,
    val url: String,
    @SerialName("thumbnail_url") val thumbnailUrl: String? = null
)

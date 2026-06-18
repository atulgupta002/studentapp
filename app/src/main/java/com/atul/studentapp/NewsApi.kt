package com.atul.studentapp

import com.google.gson.annotations.SerializedName
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

data class NewsItem(
    @SerializedName("_id") val id: String,
    val title: String,
    val source: String,
    val sourceUrl: String,
    val summary: String,
    val tags: List<String>,
    val publishedAt: String,
)

interface NewsApiService {
    @GET("news")
    suspend fun getNews(): List<NewsItem>
}

object NewsApi {
    // 10.0.2.2 is how the Android emulator reaches your Mac's localhost
    private const val BASE_URL = "http://10.0.2.2:8000/"

    val service: NewsApiService = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(NewsApiService::class.java)
}

package com.atul.studentapp

import com.google.gson.annotations.SerializedName
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

data class ResourceArticle(
    val id: String,
    val title: String,
    val content: String,
)

data class ResourceCategory(
    @SerializedName("_id") val id: String,
    val name: String,
    val priority: String,
    val order: Int,
    val articles: List<ResourceArticle>,
)

interface ResourceApiService {
    @GET("resources")
    suspend fun getCategories(): List<ResourceCategory>
}

object ResourceApi {
    val service: ResourceApiService = Retrofit.Builder()
        .baseUrl("http://10.0.2.2:8000/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(ResourceApiService::class.java)
}

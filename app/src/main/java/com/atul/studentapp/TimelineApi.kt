package com.atul.studentapp

import com.google.gson.annotations.SerializedName
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

data class Milestone(
    val label: String,
    val date: String,
)

data class TimelineItem(
    @SerializedName("_id") val id: String,
    val institution: String,
    val program: String,
    val term: String,
    val type: String,
    val milestones: List<Milestone>,
    val tags: List<String>,
)

interface TimelineApiService {
    @GET("timelines")
    suspend fun getTimelines(): List<TimelineItem>
}

object TimelineApi {
    val service: TimelineApiService = Retrofit.Builder()
        .baseUrl("http://10.0.2.2:8000/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(TimelineApiService::class.java)
}

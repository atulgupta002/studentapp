package com.atul.studentapp

import android.app.Application
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class SettingsViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences("studentapp", Context.MODE_PRIVATE)

    var schoolName by mutableStateOf(prefs.getString("school_name", "") ?: "")
    var degreeProgram by mutableStateOf(prefs.getString("degree_program", "") ?: "")
    var degreeLevel by mutableStateOf(prefs.getString("degree_level", "Master's") ?: "Master's")
    var visaType by mutableStateOf(prefs.getString("visa_type", "F-1") ?: "F-1")
    var gradTerm by mutableStateOf(prefs.getString("grad_term", "Spring") ?: "Spring")
    var gradYear by mutableStateOf(prefs.getString("grad_year", "") ?: "")
    var homeCountry by mutableStateOf(prefs.getString("home_country", "") ?: "")

    var institutions by mutableStateOf<List<String>>(emptyList())
        private set

    var saved by mutableStateOf(false)
        private set

    init {
        viewModelScope.launch {
            try {
                val timelines = TimelineApi.service.getTimelines()
                institutions = timelines.map { it.institution }.distinct().sorted()
            } catch (e: Exception) {
                // silently fail — dropdown stays empty until backend is reachable
            }
        }
    }

    fun save() {
        prefs.edit()
            .putString("school_name", schoolName)
            .putString("degree_program", degreeProgram)
            .putString("degree_level", degreeLevel)
            .putString("visa_type", visaType)
            .putString("grad_term", gradTerm)
            .putString("grad_year", gradYear)
            .putString("home_country", homeCountry)
            .apply()
        saved = true
    }

    fun clearSaved() {
        saved = false
    }
}

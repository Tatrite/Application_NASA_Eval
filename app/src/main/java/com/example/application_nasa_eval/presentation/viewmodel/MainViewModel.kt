package com.example.application_nasa_eval.presentation.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.application_nasa_eval.data.remote.ApodEntity
import com.example.application_nasa_eval.data.remote.KtorNasaApi
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.concurrent.ThreadLocalRandom

class MainViewModel : ViewModel() {
    var apodData by mutableStateOf<ApodEntity?>(null)
        private set
    
    var isLoading by mutableStateOf(true)
        private set
    
    var errorMessage by mutableStateOf<String?>(null)
        private set

    private val apiKey = "zMMPncR0Dv57ziCF1NXOMHP9v6VroUrU7Krt7VwA"

    init {
        loadApod()
    }

    fun loadApod(date: String? = null) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                apodData = KtorNasaApi.getApod(apiKey, date)
            } catch (e: Exception) {
                errorMessage = "Erreur : ${e.localizedMessage}"
            } finally {
                isLoading = false
            }
        }
    }

    fun loadRandomApod() {
        val startEpochDay = LocalDate.of(1995, 6, 16).toEpochDay()
        val endEpochDay = LocalDate.now().toEpochDay()
        val randomDay = ThreadLocalRandom.current().nextLong(startEpochDay, endEpochDay)
        val randomDate = LocalDate.ofEpochDay(randomDay).toString()
        loadApod(randomDate)
    }
}

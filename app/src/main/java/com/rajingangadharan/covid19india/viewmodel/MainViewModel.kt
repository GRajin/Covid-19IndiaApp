package com.rajingangadharan.covid19india.viewmodel

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.rajingangadharan.covid19india.model.TotalStatsData
import com.rajingangadharan.covid19india.repository.CovidDataRepository

class MainViewModel : ViewModel() {

    private val repository = CovidDataRepository // Access the singleton object

    private val _totalStats = MutableLiveData<TotalStatsData>()
    val totalStats: LiveData<TotalStatsData> get() = _totalStats

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> get() = _isLoading

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> get() = _error

    fun fetchTotalStats(context: Context) {
        _isLoading.value = true // Can use value here as it's called from main thread
        repository.getTotalStats(context.applicationContext) { result -> // Use application context
            // Use postValue as Volley callback might be on a background thread
            _isLoading.postValue(false)
            result.onSuccess { data ->
                _totalStats.postValue(data)
            }
            result.onFailure { exception ->
                _error.postValue(exception.message ?: "An unknown error occurred")
            }
        }
    }
}

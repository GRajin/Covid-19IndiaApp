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

    private val _stateWiseData = MutableLiveData<List<com.rajingangadharan.covid19india.model.StateWiseData>>()
    val stateWiseData: LiveData<List<com.rajingangadharan.covid19india.model.StateWiseData>> get() = _stateWiseData

    private val _dayWiseData = MutableLiveData<List<com.rajingangadharan.covid19india.model.DayWiseData>>()
    val dayWiseData: LiveData<List<com.rajingangadharan.covid19india.model.DayWiseData>> get() = _dayWiseData

    private val _zonesData = MutableLiveData<List<com.rajingangadharan.covid19india.model.DistrictZoneData>>()
    val zonesData: LiveData<List<com.rajingangadharan.covid19india.model.DistrictZoneData>> get() = _zonesData

    private val _districtData = MutableLiveData<List<com.rajingangadharan.covid19india.model.DistrictData>>()
    val districtData: LiveData<List<com.rajingangadharan.covid19india.model.DistrictData>> get() = _districtData

    private val _stateDailyData = MutableLiveData<List<Int>>()
    val stateDailyData: LiveData<List<Int>> get() = _stateDailyData

    private val _stateTestData = MutableLiveData<Double>()
    val stateTestData: LiveData<Double> get() = _stateTestData

    fun fetchStateWiseData(context: Context) {
        _isLoading.value = true
        repository.getStateWiseData(context.applicationContext) { result ->
            _isLoading.postValue(false)
            result.onSuccess { data ->
                _stateWiseData.postValue(data)
            }
            result.onFailure { exception ->
                _error.postValue(exception.message ?: "An unknown error occurred")
            }
        }
    }

    fun fetchDayWiseData(context: Context) {
        repository.getDayWiseData(context.applicationContext) { result ->
            result.onSuccess { data -> _dayWiseData.postValue(data) }
            result.onFailure { exception -> _error.postValue(exception.message) }
        }
    }

    fun fetchZonesData(context: Context) {
        repository.getZonesData(context.applicationContext) { result ->
            result.onSuccess { data -> _zonesData.postValue(data) }
            result.onFailure { exception -> _error.postValue(exception.message) }
        }
    }

    fun fetchDistrictData(context: Context, stateName: String, stateCode: String) {
        repository.getDistrictData(context.applicationContext, stateName, stateCode) { result ->
            result.onSuccess { data -> _districtData.postValue(data) }
            result.onFailure { exception -> _error.postValue(exception.message) }
        }
    }

    fun fetchStateDailyData(context: Context, stateCode: String) {
        repository.getStateDailyData(context.applicationContext, stateCode) { result ->
            result.onSuccess { data -> _stateDailyData.postValue(data) }
            result.onFailure { exception -> _error.postValue(exception.message) }
        }
    }

    fun fetchStateTestData(context: Context, stateName: String) {
        repository.getStateTestData(context.applicationContext, stateName) { result ->
            result.onSuccess { data -> _stateTestData.postValue(data) }
            result.onFailure { exception -> _error.postValue(exception.message) }
        }
    }
}

package com.rajingangadharan.covid19india.repository

import android.content.Context
import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import com.rajingangadharan.covid19india.model.StateWiseData
import com.rajingangadharan.covid19india.model.TotalStatsData
import org.json.JSONException
import org.json.JSONObject
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.*
import kotlin.collections.ArrayList

object CovidDataRepository {

    private const val API_URL = "https://data.covid19india.org/data.json"

    private const val API_URL_ZONES = "https://data.covid19india.org/zones.json"
    private const val API_URL_STATE_DISTRICT = "https://data.covid19india.org/v2/state_district_wise.json"
    private const val API_URL_STATE_DAILY = "https://data.covid19india.org/states_daily.json"
    private const val API_URL_STATE_TEST = "https://data.covid19india.org/state_test_data.json"

    fun getDayWiseData(context: Context, callback: (Result<List<com.rajingangadharan.covid19india.model.DayWiseData>>) -> Unit) {
        val requestQueue = Volley.newRequestQueue(context)
        val request = JsonObjectRequest(Request.Method.GET, API_URL, null,
            { response ->
                try {
                    val list = mutableListOf<com.rajingangadharan.covid19india.model.DayWiseData>()
                    val dayWise = response.getJSONArray("cases_time_series")
                    for (i in dayWise.length() - 1 downTo 0) {
                        val jo = dayWise.getJSONObject(i)
                        list.add(com.rajingangadharan.covid19india.model.DayWiseData(
                            jo.getString("dailyconfirmed"),
                            jo.getString("dailyrecovered"),
                            jo.getString("dailydeceased"),
                            jo.getString("totalconfirmed"),
                            jo.getString("totalrecovered"),
                            jo.getString("totaldeceased"),
                            jo.getString("date").uppercase(Locale.ROOT)
                        ))
                    }
                    callback(Result.success(list))
                } catch (e: Exception) {
                    callback(Result.failure(e))
                }
            },
            { error -> callback(Result.failure(error)) }
        )
        requestQueue.add(request)
    }

    fun getZonesData(context: Context, callback: (Result<List<com.rajingangadharan.covid19india.model.DistrictZoneData>>) -> Unit) {
        val requestQueue = Volley.newRequestQueue(context)
        val request = JsonObjectRequest(Request.Method.GET, API_URL_ZONES, null,
            { response ->
                try {
                    val list = mutableListOf<com.rajingangadharan.covid19india.model.DistrictZoneData>()
                    val zones = response.getJSONArray("zones")
                    for (i in 0 until zones.length()) {
                        val jo = zones.getJSONObject(i)
                        list.add(com.rajingangadharan.covid19india.model.DistrictZoneData(
                            jo.getString("district"),
                            jo.getString("zone")
                        ))
                    }
                    callback(Result.success(list))
                } catch (e: Exception) {
                    callback(Result.failure(e))
                }
            },
            { error -> callback(Result.failure(error)) }
        )
        requestQueue.add(request)
    }

    
    fun getDistrictData(context: Context, stateName: String, stateCode: String, callback: (Result<List<com.rajingangadharan.covid19india.model.DistrictData>>) -> Unit) {
        val requestQueue = Volley.newRequestQueue(context)
        val request = com.android.volley.toolbox.JsonArrayRequest(Request.Method.GET, API_URL_STATE_DISTRICT, null,
            { response ->
                try {
                    val list = mutableListOf<com.rajingangadharan.covid19india.model.DistrictData>()
                    for (i in 0 until response.length()) {
                        val single = response.getJSONObject(i)
                        val stName = single.getString("state")
                        val stCode = single.optString("statecode", "")
                        
                        if (stName.equals(stateName, ignoreCase = true) || stCode.equals(stateCode, ignoreCase = true)) {
                            val districtData = single.getJSONArray("districtData")
                            for (j in 0 until districtData.length()) {
                                val districts = districtData.getJSONObject(j)
                                val district = districts.getString("district").uppercase(Locale.ROOT)
                                val active = districts.getString("active")
                                val confirm = districts.getString("confirmed")
                                val dead = districts.getString("deceased")
                                val recovered = districts.getString("recovered")
                                
                                val delta = districts.optJSONObject("delta")
                                var delCon = ""
                                var delRec = ""
                                var delDead = ""
                                
                                if (delta != null) {
                                    val dCon = delta.optInt("confirmed", 0)
                                    delCon = if (dCon >= 0) "↑$dCon" else "↓${Math.abs(dCon)}"
                                    
                                    val dRec = delta.optInt("recovered", 0)
                                    delRec = if (dRec >= 0) "↑$dRec" else "↓${Math.abs(dRec)}"
                                    
                                    val dDead = delta.optInt("deceased", 0)
                                    delDead = if (dDead >= 0) "↑$dDead" else "↓${Math.abs(dDead)}"
                                }
                                
                                list.add(com.rajingangadharan.covid19india.model.DistrictData(
                                    district, confirm, active, recovered, dead, delCon, delRec, delDead
                                ))
                            }
                            break
                        }
                    }
                    callback(Result.success(list))
                } catch (e: Exception) {
                    callback(Result.failure(e))
                }
            },
            { error -> callback(Result.failure(error)) }
        )
        requestQueue.add(request)
    }

    fun getStateDailyData(context: Context, stateCode: String, callback: (Result<List<Int>>) -> Unit) {
        val requestQueue = Volley.newRequestQueue(context)
        val request = JsonObjectRequest(Request.Method.GET, API_URL_STATE_DAILY, null,
            { response ->
                try {
                    val stateDaily = response.getJSONArray("states_daily")
                    val list = mutableListOf<Int>()
                    var count = 0
                    for (i in stateDaily.length() - 1 downTo 0) {
                        val obj = stateDaily.getJSONObject(i)
                        if (count < 20 && obj.getString("status") == "Confirmed") {
                            val confirmStr = obj.optString(stateCode.lowercase(Locale.ROOT), "0")
                            val confirm = if (confirmStr.isEmpty()) 0 else confirmStr.toInt()
                            list.add(confirm)
                            count++
                        }
                    }
                    callback(Result.success(list))
                } catch (e: Exception) {
                    callback(Result.failure(e))
                }
            },
            { error -> callback(Result.failure(error)) }
        )
        requestQueue.add(request)
    }

    fun getStateTestData(context: Context, stateName: String, callback: (Result<Double>) -> Unit) {
        val requestQueue = Volley.newRequestQueue(context)
        val request = JsonObjectRequest(Request.Method.GET, API_URL_STATE_TEST, null,
            { response ->
                try {
                    val stateTest = response.getJSONArray("states_tested_data")
                    var dblTest = 0.0
                    for (i in 0 until stateTest.length()) {
                        val state = stateTest.getJSONObject(i)
                        if (state.getString("state").equals(stateName, ignoreCase = true)) {
                            val totalTestedStr = state.optString("totaltested", "")
                            if (totalTestedStr.isNotEmpty()) {
                                dblTest = totalTestedStr.toDouble()
                            }
                        }
                    }
                    callback(Result.success(dblTest))
                } catch (e: Exception) {
                    callback(Result.failure(e))
                }
            },
            { error -> callback(Result.failure(error)) }
        )
        requestQueue.add(request)
    }


    fun getTotalStats(context: Context, callback: (Result<TotalStatsData>) -> Unit) {
        val requestQueue = Volley.newRequestQueue(context)
        val jsonObjectRequest = JsonObjectRequest(
            Request.Method.GET, API_URL, null,
            { response ->
                try {
                    val stateWiseArray = response.getJSONArray("statewise")
                    var totalData: JSONObject? = null
                    for (i in 0 until stateWiseArray.length()) {
                        val stateObject = stateWiseArray.getJSONObject(i)
                        if (stateObject.getString("state") == "Total") {
                            totalData = stateObject
                            break
                        }
                    }

                    if (totalData != null) {
                        val confirmed = totalData.getString("confirmed")
                        val active = totalData.getString("active")
                        val recovered = totalData.getString("recovered")
                        val deaths = totalData.getString("deaths")

                        // Format Last Updated Time
                        val formatIn = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault())
                        val formatOut = SimpleDateFormat("dd/MM/yyyy hh:mm:ss aa", Locale.getDefault())
                        val date = formatIn.parse(totalData.getString("lastupdatedtime"))
                        val lastUpdatedTime = if (date != null) "Last Updated: ${formatOut.format(date)}" else "N/A"

                        // Format Delta Confirmed
                        val deltaConfirmedVal = totalData.getInt("deltaconfirmed")
                        val deltaConfirmed = when {
                            deltaConfirmedVal > 0 -> "↑${deltaConfirmedVal}"
                            deltaConfirmedVal < 0 -> "↓${Math.abs(deltaConfirmedVal)}"
                            else -> "" // Or handle 0 case if needed
                        }

                        // Format Delta Recovered
                        val deltaRecoveredVal = totalData.getInt("deltarecovered")
                        val deltaRecovered = when {
                            deltaRecoveredVal > 0 -> "↑${deltaRecoveredVal}"
                            deltaRecoveredVal < 0 -> "↓${Math.abs(deltaRecoveredVal)}"
                             else -> "" // Or handle 0 case if needed
                        }

                         // Format Delta Deaths
                        val deltaDeathsVal = totalData.getInt("deltadeaths")
                        val deltaDeaths = when {
                            deltaDeathsVal > 0 -> "↑${deltaDeathsVal}"
                            deltaDeathsVal < 0 -> "↓${Math.abs(deltaDeathsVal)}"
                             else -> "" // Or handle 0 case if needed
                        }


                        val totalStats = TotalStatsData(
                            confirmed = confirmed,
                            active = active,
                            recovered = recovered,
                            deaths = deaths,
                            lastUpdatedTime = lastUpdatedTime,
                            deltaConfirmed = deltaConfirmed,
                            deltaRecovered = deltaRecovered,
                            deltaDeaths = deltaDeaths
                        )
                        callback(Result.success(totalStats))
                    } else {
                        callback(Result.failure(Exception("Total data not found in API response")))
                    }

                } catch (e: JSONException) {
                    callback(Result.failure(e))
                } catch (e: ParseException) {
                    callback(Result.failure(e))
                }
            },
            { error ->
                callback(Result.failure(error))
            }
        )
        requestQueue.add(jsonObjectRequest)
        requestQueue.cache.clear() // Optional: Clear cache if fresh data is always needed
    }

    fun getStateWiseData(context: Context, callback: (Result<List<StateWiseData>>) -> Unit) {
        val requestQueue = Volley.newRequestQueue(context)
        val jsonObjectRequest = JsonObjectRequest(
            Request.Method.GET, API_URL, null,
            { response ->
                val stateList = ArrayList<StateWiseData>()
                try {
                    val stateWiseArray = response.getJSONArray("statewise")
                    for (i in 0 until stateWiseArray.length()) {
                        val stateObject = stateWiseArray.getJSONObject(i)
                        if (stateObject.getString("state") != "Total") {
                            val stateName = stateObject.getString("state").uppercase(Locale.ROOT)
                            val stateCode = stateObject.getString("statecode")
                            val confirmed = stateObject.getString("confirmed")
                            val active = stateObject.getString("active")
                            val recovered = stateObject.getString("recovered")
                            val deaths = stateObject.getString("deaths")

                             // Format Last Updated Time
                            val formatIn = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault())
                            val formatOut = SimpleDateFormat("dd/MM/yyyy hh:mm:ss aa", Locale.getDefault())
                            val date = formatIn.parse(stateObject.getString("lastupdatedtime"))
                            val lastUpdatedTime = if (date != null) "Last Updated: ${formatOut.format(date)}" else "N/A"

                             // Format Delta Confirmed
                            val deltaConfirmedVal = stateObject.getInt("deltaconfirmed")
                            val deltaConfirmed = when {
                                deltaConfirmedVal > 0 -> "↑${deltaConfirmedVal}"
                                deltaConfirmedVal < 0 -> "↓${Math.abs(deltaConfirmedVal)}"
                                else -> "" // Or handle 0 case if needed
                            }

                            // Format Delta Recovered
                            val deltaRecoveredVal = stateObject.getInt("deltarecovered")
                            val deltaRecovered = when {
                                deltaRecoveredVal > 0 -> "↑${deltaRecoveredVal}"
                                deltaRecoveredVal < 0 -> "↓${Math.abs(deltaRecoveredVal)}"
                                else -> "" // Or handle 0 case if needed
                            }

                            // Format Delta Deaths
                            val deltaDeathsVal = stateObject.getInt("deltadeaths")
                            val deltaDeaths = when {
                                deltaDeathsVal > 0 -> "↑${deltaDeathsVal}"
                                deltaDeathsVal < 0 -> "↓${Math.abs(deltaDeathsVal)}"
                                else -> "" // Or handle 0 case if needed
                            }


                            val stateData = StateWiseData(
                                stateName,
                                stateCode,
                                confirmed,
                                active,
                                recovered,
                                deaths,
                                lastUpdatedTime,
                                deltaConfirmed,
                                deltaRecovered,
                                deltaDeaths
                            )
                            stateList.add(stateData)
                        }
                    }
                    callback(Result.success(stateList))

                } catch (e: JSONException) {
                    callback(Result.failure(e))
                } catch (e: ParseException) {
                     callback(Result.failure(e))
                }
            },
            { error ->
                 callback(Result.failure(error))
            }
        )
        requestQueue.add(jsonObjectRequest)
        requestQueue.cache.clear() // Optional: Clear cache
    }
}

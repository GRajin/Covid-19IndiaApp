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

    private const val API_URL = "https://api.covid19india.org/data.json"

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

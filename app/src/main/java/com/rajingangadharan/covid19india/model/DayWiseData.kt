package com.rajingangadharan.covid19india.model

data class DayWiseData(
    val dailyConfirmed: String,
    val dailyRecovered: String,
    val dailyDeceased: String,
    val totalConfirmed: String,
    val totalRecovered: String,
    val totalDeceased: String,
    val date: String
)

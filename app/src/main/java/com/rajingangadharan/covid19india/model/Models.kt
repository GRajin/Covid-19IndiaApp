package com.rajingangadharan.covid19india.model

data class DistrictZoneData(
    val district: String,
    val zone: String
)

data class DistrictData(
    val district: String,
    val disConfirm: String,
    val disActive: String,
    val disRecover: String,
    val disDead: String,
    val disDelCon: String,
    val disDelRec: String,
    val disDelDead: String,
    val zoneColor: String? = null // Combines both API responses
)

data class StateDailyData(
    val date: String,
    val confirmed: String,
    val recovered: String,
    val deceased: String
)

data class StateTestData(
    val date: String,
    val testPositivityRate: String,
    val totalTested: String
)

package com.rajingangadharan.covid19india.model

data class TotalStatsData(
    val confirmed: String?,
    val active: String?,
    val recovered: String?,
    val deaths: String?,
    val lastUpdatedTime: String?,
    val deltaConfirmed: String?, // Using String to easily accommodate ↑/↓ arrows later
    val deltaRecovered: String?,
    val deltaDeaths: String?
)

package com.example.tripy.domain.model

data class ContinentStat(val continent: Continent, val visited: Int, val total: Int)

data class Stats(
    val visited: Int,
    val trips: Int,
    val wishlist: Int,
    val worldPercent: Int,
    val continents: List<ContinentStat>,
)

package com.example.tripy.domain.usecase

import com.example.tripy.domain.model.Country
import com.example.tripy.domain.model.Grade
import com.example.tripy.domain.model.Progress

object ProgressRules {
    const val XP_COUNTRY = 100
    const val XP_NEW_CONTINENT = 250
    const val XP_TRIP = 50
    const val XP_ENTRY = 10

    fun xp(visited: List<Country>, tripCount: Int, entryCount: Int): Int =
        visited.size * XP_COUNTRY +
            visited.mapNotNull { it.continent }.distinct().size * XP_NEW_CONTINENT +
            tripCount * XP_TRIP +
            entryCount * XP_ENTRY

    fun progress(xp: Int): Progress {
        val grade = Grade.entries.last { xp >= it.minXp }
        return Progress(xp, grade, Grade.entries.getOrNull(grade.ordinal + 1))
    }
}

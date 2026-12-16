package com.example.tripy.domain.model

enum class Grade(val label: String, val minXp: Int) {
    TOURIST("Touriste", 0),
    BACKPACKER("Baroudeur", 200),
    GLOBETROTTER("Globe-trotter", 500),
    EXPLORER("Explorateur", 1_000),
    LEGEND("Légende", 2_000),
}

data class Progress(
    val xp: Int,
    val grade: Grade,
    val nextGrade: Grade?,
) {
    val xpToNext: Int get() = nextGrade?.let { it.minXp - xp } ?: 0
    val gradeProgress: Float
        get() = nextGrade?.let { (xp - grade.minXp).toFloat() / (it.minXp - grade.minXp) } ?: 1f
}

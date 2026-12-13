package com.example.tripy.data.local

import androidx.room.TypeConverter

/** Listes de textes stockées dans une seule colonne (langues, monnaies). */
class Converters {
    @TypeConverter
    fun fromList(values: List<String>): String = values.joinToString(SEPARATOR)

    @TypeConverter
    fun toList(value: String): List<String> = if (value.isEmpty()) emptyList() else value.split(SEPARATOR)

    private companion object {
        // Caractère de contrôle « séparateur d'unités » : n'apparaît jamais dans un nom.
        const val SEPARATOR = "\u001F"
    }
}

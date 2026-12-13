package com.example.tripy.data.local.status

import androidx.room.Entity
import androidx.room.ForeignKey
import com.example.tripy.data.local.user.UserEntity
import com.example.tripy.domain.model.CountryMark
import com.example.tripy.domain.model.CountryStatus
import com.example.tripy.domain.model.Priority

@Entity(
    tableName = "country_status",
    primaryKeys = ["userId", "countryCode"],
    foreignKeys = [
        ForeignKey(entity = UserEntity::class, parentColumns = ["id"], childColumns = ["userId"], onDelete = ForeignKey.CASCADE),
    ],
)
data class CountryStatusEntity(
    val userId: Long,
    val countryCode: String,
    /** Nom de l'enum [CountryStatus]. */
    val status: String,
    /** Nom de l'enum [Priority]. */
    val priority: String,
    val updatedAt: Long,
)

fun CountryStatusEntity.toMarkOrNull(): CountryMark? {
    val status = CountryStatus.entries.firstOrNull { it.name == status } ?: return null
    val priority = Priority.entries.firstOrNull { it.name == priority } ?: Priority.MEDIUM
    return CountryMark(status, priority)
}

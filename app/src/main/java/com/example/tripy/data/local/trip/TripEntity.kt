package com.example.tripy.data.local.trip

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.tripy.data.local.user.UserEntity
import com.example.tripy.domain.model.Trip
import java.time.LocalDate

@Entity(
    tableName = "trip",
    foreignKeys = [
        ForeignKey(entity = UserEntity::class, parentColumns = ["id"], childColumns = ["userId"], onDelete = ForeignKey.CASCADE),
    ],
    indices = [Index("userId")],
)
data class TripEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val title: String,
    val countryCode: String,
    val startDate: Long,
    val endDate: Long?,
    val favorite: Boolean = false,
    val createdAt: Long,
)

fun TripEntity.toDomain() = Trip(
    id = id,
    title = title,
    countryCode = countryCode,
    startDate = LocalDate.ofEpochDay(startDate),
    endDate = endDate?.let(LocalDate::ofEpochDay),
    favorite = favorite,
)

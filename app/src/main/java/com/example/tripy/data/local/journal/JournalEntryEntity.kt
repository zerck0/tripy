package com.example.tripy.data.local.journal

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.tripy.data.local.trip.TripEntity
import com.example.tripy.data.local.user.UserEntity
import com.example.tripy.domain.model.JournalEntry
import java.time.LocalDate

@Entity(
    tableName = "journal_entry",
    foreignKeys = [
        ForeignKey(entity = UserEntity::class, parentColumns = ["id"], childColumns = ["userId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = TripEntity::class, parentColumns = ["id"], childColumns = ["tripId"], onDelete = ForeignKey.CASCADE),
    ],
    indices = [Index("userId"), Index("tripId")],
)
data class JournalEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val tripId: Long,
    val date: Long,
    val text: String,
    val createdAt: Long,
)

data class TripEntryCount(val tripId: Long, val count: Int)

fun JournalEntryEntity.toDomain() = JournalEntry(
    id = id,
    tripId = tripId,
    date = LocalDate.ofEpochDay(date),
    text = text,
)

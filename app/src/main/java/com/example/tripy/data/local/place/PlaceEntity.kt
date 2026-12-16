package com.example.tripy.data.local.place

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.tripy.data.local.trip.TripEntity
import com.example.tripy.domain.model.GeoPoint
import com.example.tripy.domain.model.Place
import com.example.tripy.domain.model.PlaceType

// Rattaché au voyage (lui-même rattaché à l'utilisateur) : supprimer le voyage supprime ses lieux.
@Entity(
    tableName = "place",
    foreignKeys = [
        ForeignKey(entity = TripEntity::class, parentColumns = ["id"], childColumns = ["tripId"], onDelete = ForeignKey.CASCADE),
    ],
    indices = [Index("tripId")],
)
data class PlaceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tripId: Long,
    val name: String,
    val type: String,
    val latitude: Double?,
    val longitude: Double?,
    val note: String,
)

fun PlaceEntity.toDomain() = Place(
    id = id,
    tripId = tripId,
    name = name,
    type = PlaceType.valueOf(type),
    position = if (latitude != null && longitude != null) GeoPoint(latitude, longitude) else null,
    note = note,
)

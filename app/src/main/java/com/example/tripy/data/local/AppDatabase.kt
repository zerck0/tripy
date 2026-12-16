package com.example.tripy.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.tripy.data.local.country.CountryDao
import com.example.tripy.data.local.country.CountryEntity
import com.example.tripy.data.local.journal.JournalEntryDao
import com.example.tripy.data.local.journal.JournalEntryEntity
import com.example.tripy.data.local.place.PlaceDao
import com.example.tripy.data.local.place.PlaceEntity
import com.example.tripy.data.local.status.CountryStatusDao
import com.example.tripy.data.local.status.CountryStatusEntity
import com.example.tripy.data.local.trip.TripDao
import com.example.tripy.data.local.trip.TripEntity
import com.example.tripy.data.local.user.UserDao
import com.example.tripy.data.local.user.UserEntity

// Une seule base : cache des API + données de l'utilisateur. Les autres tables arrivent avec leurs features.
@Database(
    entities = [UserEntity::class, CountryEntity::class, CountryStatusEntity::class, TripEntity::class, JournalEntryEntity::class, PlaceEntity::class],
    version = 5,
    exportSchema = true,
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun countryDao(): CountryDao
    abstract fun countryStatusDao(): CountryStatusDao
    abstract fun tripDao(): TripDao
    abstract fun journalEntryDao(): JournalEntryDao
    abstract fun placeDao(): PlaceDao
}

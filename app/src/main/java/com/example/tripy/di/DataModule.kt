package com.example.tripy.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.room.Room
import com.example.tripy.data.local.AppDatabase
import com.example.tripy.data.local.country.CountryDao
import com.example.tripy.data.local.journal.JournalEntryDao
import com.example.tripy.data.local.place.PlaceDao
import com.example.tripy.data.local.status.CountryStatusDao
import com.example.tripy.data.local.trip.TripDao
import com.example.tripy.data.local.user.UserDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "tripy.db")
            // Pendant le développement : un changement de schéma recrée la base.
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()

    @Provides
    fun provideUserDao(database: AppDatabase): UserDao = database.userDao()

    @Provides
    fun provideCountryDao(database: AppDatabase): CountryDao = database.countryDao()

    @Provides
    fun provideCountryStatusDao(database: AppDatabase): CountryStatusDao = database.countryStatusDao()

    @Provides
    fun provideTripDao(database: AppDatabase): TripDao = database.tripDao()

    @Provides
    fun provideJournalEntryDao(database: AppDatabase): JournalEntryDao = database.journalEntryDao()

    @Provides
    fun providePlaceDao(database: AppDatabase): PlaceDao = database.placeDao()

    @Provides
    @Singleton
    fun provideSessionDataStore(@ApplicationContext context: Context): DataStore<Preferences> =
        PreferenceDataStoreFactory.create { context.preferencesDataStoreFile("session") }
}

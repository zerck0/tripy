package com.example.tripy.di

import com.example.tripy.data.repository.CountryRepositoryImpl
import com.example.tripy.data.repository.CountryStatusRepositoryImpl
import com.example.tripy.data.repository.JournalRepositoryImpl
import com.example.tripy.data.repository.TripRepositoryImpl
import com.example.tripy.domain.repository.CountryRepository
import com.example.tripy.domain.repository.CountryStatusRepository
import com.example.tripy.domain.repository.JournalRepository
import com.example.tripy.domain.repository.TripRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class CountryModule {

    @Binds
    @Singleton
    abstract fun bindCountryRepository(impl: CountryRepositoryImpl): CountryRepository

    @Binds
    @Singleton
    abstract fun bindCountryStatusRepository(impl: CountryStatusRepositoryImpl): CountryStatusRepository

    @Binds
    @Singleton
    abstract fun bindTripRepository(impl: TripRepositoryImpl): TripRepository

    @Binds
    @Singleton
    abstract fun bindJournalRepository(impl: JournalRepositoryImpl): JournalRepository
}

package com.example.tripy.di

import com.example.tripy.data.local.session.DataStoreSessionStore
import com.example.tripy.data.local.session.SessionStore
import com.example.tripy.data.repository.AuthRepositoryImpl
import com.example.tripy.data.security.PasswordHasher
import com.example.tripy.data.security.Pbkdf2PasswordHasher
import com.example.tripy.domain.repository.AuthRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AuthModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    abstract fun bindSessionStore(impl: DataStoreSessionStore): SessionStore

    @Binds
    abstract fun bindPasswordHasher(impl: Pbkdf2PasswordHasher): PasswordHasher
}

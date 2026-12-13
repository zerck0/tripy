package com.example.tripy.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.tripy.data.local.user.UserDao
import com.example.tripy.data.local.user.UserEntity

// Une seule base : cache des API + données de l'utilisateur. Les autres tables arrivent avec leurs features.
@Database(entities = [UserEntity::class], version = 1, exportSchema = true)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
}

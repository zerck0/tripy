package com.example.tripy.data.local.user

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    /** Insère et renvoie l'id généré. Échoue si le pseudo existe déjà (index unique). */
    @Insert
    suspend fun insert(user: UserEntity): Long

    /** Recherche insensible à la casse : « Tom » et « tom » sont le même compte. */
    @Query("SELECT * FROM user WHERE username = :username COLLATE NOCASE LIMIT 1")
    suspend fun findByUsername(username: String): UserEntity?

    @Query("SELECT * FROM user WHERE id = :id")
    fun observeById(id: Long): Flow<UserEntity?>

    @Query("UPDATE user SET username = :username WHERE id = :id")
    suspend fun updateUsername(id: Long, username: String)
}

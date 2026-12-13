package com.example.tripy.data.local.user

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.tripy.domain.model.User

@Entity(tableName = "user", indices = [Index(value = ["username"], unique = true)])
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val username: String,
    /** Hash PBKDF2 du mot de passe (Base64), jamais le mot de passe en clair. */
    val passwordHash: String,
    /** Sel aléatoire propre à l'utilisateur (Base64). */
    val salt: String,
    val createdAt: Long,
)

fun UserEntity.toDomain() = User(id = id, username = username)

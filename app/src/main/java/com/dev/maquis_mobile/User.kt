package com.dev.maquis_mobile

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val username: String,
    val password: String,
    val role: String, // "gerant" ou "serveur" par exemple
    val pin: String? = null // PIN uniquement pour le gérant
)


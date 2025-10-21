package com.dev.maquis_mobile

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "boissons")
data class Boisson(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nom: String,
    val format: String,
    val prix: Int,
    var quantite: Int, // Le stock
    val imagePath: String? = null // Chemin d'accès à l'image (URI sous forme de String)
)

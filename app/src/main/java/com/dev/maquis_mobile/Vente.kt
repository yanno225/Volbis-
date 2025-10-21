package com.dev.maquis_mobile

data class Vente(
    val id: Int,
    val nomProduit: String,
    val quantite: Int,
    val prixTotal: Double,
    val date: String
)


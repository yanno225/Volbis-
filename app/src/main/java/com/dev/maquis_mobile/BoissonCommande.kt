package com.dev.maquis_mobile

data class BoissonCommande(
    val id: Int,
    val idCommande: Int,
    val idBoisson: Int,
    val quantite: Int,
    val prixUnitaire: Int,
    val sousTotal: Int,
    val marque: String,
    val format: String
)


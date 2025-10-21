package com.dev.maquis_mobile

data class VenteJournaliere(
    val id: Int,
    val dateJour: String,
    val totalUnitesVendues: Int,
    val revenuBrut: Int
)


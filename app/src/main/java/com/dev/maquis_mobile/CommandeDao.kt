package com.dev.maquis_mobile

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CommandeDao {

    @Insert
    suspend fun insertCommande(commande: Commande): Long

    @Insert
    suspend fun insertBoissonCommandeJoin(join: BoissonCommandeJoin)

    // Exemple de requête pour obtenir toutes les commandes avec leurs boissons (nécessite une classe de relation)
    // Pour l'instant, nous nous concentrons sur l'insertion
    @Query("SELECT * FROM commandes ORDER BY date DESC")
    fun getAllCommandes(): Flow<List<Commande>>
}

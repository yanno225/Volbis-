package com.dev.maquis_mobile

import kotlinx.coroutines.flow.Flow

class MaquisRepository(private val boissonDao: BoissonDao, private val commandeDao: CommandeDao) {

    // Boisson-related methods
    val toutesLesBoissons: Flow<List<Boisson>> = boissonDao.getAllBoissons()

    suspend fun ajouterBoisson(boisson: Boisson) {
        boissonDao.insert(boisson)
    }

    suspend fun mettreAJourStock(boissonId: Int, quantiteAjoutee: Int) {
        boissonDao.increaseStock(boissonId, quantiteAjoutee)
    }

    // Commande-related methods
    val toutesLesCommandes: Flow<List<Commande>> = commandeDao.getAllCommandes()

    suspend fun creerCommande(commande: Commande, boissons: List<BoissonSelection>) {
        // 1. Insérer la commande et récupérer son ID
        val idCommande = commandeDao.insertCommande(commande)

        // 2. Pour chaque boisson dans la commande
        boissons.forEach { boissonSelection ->
            // a. Créer l'entrée dans la table de jointure
            val join = BoissonCommandeJoin(
                boissonId = boissonSelection.boisson.id,
                commandeId = idCommande.toInt(),
                quantite = boissonSelection.quantite
            )
            commandeDao.insertBoissonCommandeJoin(join)

            // b. Mettre à jour le stock de la boisson
            boissonDao.decreaseStock(boissonSelection.boisson.id, boissonSelection.quantite)
        }
    }
}

package com.dev.maquis_mobile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class VentesViewModel @Inject constructor(
    private val commandeDao: CommandeDao,
    private val boissonDao: BoissonDao
) : ViewModel() {
    private val _ventes = MutableStateFlow<List<Vente>>(emptyList())
    val ventes: StateFlow<List<Vente>> = _ventes.asStateFlow()

    init {
        viewModelScope.launch {
            // Observer les commandes depuis Room
            commandeDao.getAllCommandes().collectLatest { commandes ->
                // Convertir les commandes en ventes pour l'affichage
                val ventesListe = mutableListOf<Vente>()
                val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())

                commandes.forEach { commande ->
                    ventesListe.add(
                        Vente(
                            id = commande.id,
                            nomProduit = "Commande #${commande.id} - Table ${commande.tableNum}",
                            quantite = 1, // On peut calculer le total des produits si besoin
                            prixTotal = commande.total.toDouble(),
                            date = dateFormat.format(commande.date)
                        )
                    )
                }

                _ventes.value = ventesListe
            }
        }
    }
}

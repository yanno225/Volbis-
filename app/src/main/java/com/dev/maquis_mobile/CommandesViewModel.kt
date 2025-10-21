package com.dev.maquis_mobile

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import com.dev.maquis_mobile.util.Event
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CommandesViewModel @Inject constructor(
    private val repository: MaquisRepository
) : ViewModel() {

    // La liste brute de boissons de la DB
    private val _boissonsDisponibles = repository.toutesLesBoissons.asLiveData()

    // Map pour garder en mémoire la quantité sélectionnée pour chaque boisson
    private val _quantitesSelectionnees = MutableLiveData<MutableMap<Int, Int>>(mutableMapOf())

    // LiveData exposé à la vue, qui combine les boissons et leurs quantités
    val boissonsPourCommande: LiveData<List<Pair<Boisson, Int>>> = _boissonsDisponibles.map { boissons ->
        boissons.map { boisson ->
            val quantite = _quantitesSelectionnees.value?.get(boisson.id) ?: 0
            Pair(boisson, quantite)
        }
    }

    val totalCommande: LiveData<Int> = _quantitesSelectionnees.map { quantites ->
        val boissons = _boissonsDisponibles.value ?: emptyList()
        quantites.entries.sumOf { (boissonId, quantite) ->
            val boisson = boissons.find { it.id == boissonId }
            (boisson?.prix ?: 0) * quantite
        }
    }

    // Événement pour la navigation ou l'affichage de Toasts
    private val _evenementCommandeValidee = MutableLiveData<Event<Unit>>()
    val evenementCommandeValidee: LiveData<Event<Unit>> = _evenementCommandeValidee

    fun onQuantiteChange(boisson: Boisson, nouvelleQuantite: Int) {
        val quantites = _quantitesSelectionnees.value ?: mutableMapOf()
        if (nouvelleQuantite > 0) {
            quantites[boisson.id] = nouvelleQuantite
        } else {
            quantites.remove(boisson.id)
        }
        _quantitesSelectionnees.value = quantites
    }

    fun validerCommande(tableNum: String) {
        val selections = _quantitesSelectionnees.value?.filter { it.value > 0 } ?: emptyMap()
        if (tableNum.isBlank() || selections.isEmpty()) {
            // Gérer l'erreur
            return
        }

        val boissons = _boissonsDisponibles.value ?: return

        viewModelScope.launch {
            val total = totalCommande.value ?: 0
            val nouvelleCommande = Commande(tableNum = tableNum, total = total)

            val boissonsPourRepo = selections.mapNotNull { (boissonId, quantite) ->
                boissons.find { it.id == boissonId }?.let { boisson ->
                    BoissonSelection(boisson, quantite)
                }
            }

            repository.creerCommande(nouvelleCommande, boissonsPourRepo)
            
            // Reset et envoi de l'événement
            _quantitesSelectionnees.value = mutableMapOf()
            _evenementCommandeValidee.value = Event(Unit)
        }
    }
} 

// La data class BoissonSelection est nécessaire pour le Repository
// Il est mieux de la définir dans son propre fichier
data class BoissonSelection(val boisson: Boisson, val quantite: Int)

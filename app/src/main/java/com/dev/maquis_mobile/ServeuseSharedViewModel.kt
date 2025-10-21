package com.dev.maquis_mobile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class ValidationResult {
    object Success : ValidationResult()
    data class StockInsuffisant(val boissons: List<String>) : ValidationResult()
    data class Error(val message: String) : ValidationResult()
}

data class PanierItem(val boisson: Boisson, val quantite: Int)

@HiltViewModel
class ServeuseSharedViewModel @Inject constructor(
    private val boissonDao: BoissonDao,
    private val commandeDao: CommandeDao
) : ViewModel() {
    // Liste des boissons depuis la base
    val boissons = boissonDao.getAllBoissons()

    // Panier partagé (avec quantités)
    private val _panier = MutableStateFlow<List<PanierItem>>(emptyList())
    val panier: StateFlow<List<PanierItem>> = _panier.asStateFlow()

    private val _validationResult = MutableStateFlow<ValidationResult?>(null)
    val validationResult: StateFlow<ValidationResult?> = _validationResult.asStateFlow()

    fun ajouterAuPanier(boisson: Boisson) {
        _panier.update { current ->
            val index = current.indexOfFirst { it.boisson.id == boisson.id }
            if (index >= 0) {
                current.mapIndexed { i, item ->
                    if (i == index) item.copy(quantite = item.quantite + 1) else item
                }
            } else {
                current + PanierItem(boisson, 1)
            }
        }
    }

    fun diminuerQuantite(boisson: Boisson) {
        _panier.update { current ->
            val index = current.indexOfFirst { it.boisson.id == boisson.id }
            if (index >= 0) {
                val item = current[index]
                if (item.quantite > 1) {
                    current.mapIndexed { i, panierItem ->
                        if (i == index) panierItem.copy(quantite = panierItem.quantite - 1) else panierItem
                    }
                } else {
                    current.filterIndexed { i, _ -> i != index }
                }
            } else {
                current
            }
        }
    }

    fun supprimerDuPanier(boisson: Boisson) {
        _panier.update { current ->
            current.filter { it.boisson.id != boisson.id }
        }
    }

    fun viderPanier() {
        _panier.value = emptyList()
    }

    suspend fun verifierStock(): ValidationResult {
        val panierCourant = _panier.value
        val boissonsInsuffisantes = mutableListOf<String>()
        for (item in panierCourant) {
            val boissonActuelle = boissonDao.getBoissonById(item.boisson.id)
            if (boissonActuelle == null || boissonActuelle.quantite < item.quantite) {
                boissonsInsuffisantes.add("${item.boisson.nom} (Stock: ${boissonActuelle?.quantite ?: 0}, Demandé: ${item.quantite})")
            }
        }
        return if (boissonsInsuffisantes.isEmpty()) {
            ValidationResult.Success
        } else {
            ValidationResult.StockInsuffisant(boissonsInsuffisantes)
        }
    }

    // Pourrait contenir la logique de validation de commande
    fun validerCommande(tableNum: String = "1") {
        viewModelScope.launch {
            val panierCourant = _panier.value
            if (panierCourant.isEmpty()) {
                _validationResult.value = ValidationResult.Error("Le panier est vide")
                return@launch
            }
            val stockCheck = verifierStock()
            if (stockCheck !is ValidationResult.Success) {
                _validationResult.value = stockCheck
                return@launch
            }
            val total = panierCourant.sumOf { it.boisson.prix * it.quantite }
            val commande = Commande(tableNum = tableNum, total = total, status = CommandeStatus.TERMINE)
            val commandeId = commandeDao.insertCommande(commande).toInt()
            for (item in panierCourant) {
                val join = BoissonCommandeJoin(
                    boissonId = item.boisson.id,
                    commandeId = commandeId,
                    quantite = item.quantite
                )
                commandeDao.insertBoissonCommandeJoin(join)
                boissonDao.decreaseStock(item.boisson.id, item.quantite)
            }
            _validationResult.value = ValidationResult.Success
            viderPanier()
        }
    }

    fun resetValidationResult() {
        _validationResult.value = null
    }
}

package com.dev.maquis_mobile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddProductViewModel @Inject constructor(
    private val repository: MaquisRepository
) : ViewModel() {

    fun ajouterProduit(nom: String, format: String, prix: Int, stockInitial: Int) {
        if (nom.isBlank() || format.isBlank() || prix <= 0) {
            // Gérer l'erreur
            return
        }
        val nouvelleBoisson = Boisson(nom = nom, format = format, prix = prix, quantite = stockInitial)
        viewModelScope.launch {
            repository.ajouterBoisson(nouvelleBoisson)
        }
    }
}

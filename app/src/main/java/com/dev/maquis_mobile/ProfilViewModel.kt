package com.dev.maquis_mobile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfilViewModel @Inject constructor(
    private val commandeDao: CommandeDao
) : ViewModel() {
    private val _nombreCommandes = MutableStateFlow(0)
    val nombreCommandes: StateFlow<Int> = _nombreCommandes.asStateFlow()

    private val _recettes = MutableStateFlow(0.0)
    val recettes: StateFlow<Double> = _recettes.asStateFlow()

    private val _tablesOccupees = MutableStateFlow(0)
    val tablesOccupees: StateFlow<Int> = _tablesOccupees.asStateFlow()

    init {
        viewModelScope.launch {
            commandeDao.getAllCommandes().collect { commandes ->
                _nombreCommandes.value = commandes.size
                _recettes.value = commandes.sumOf { it.total.toDouble() }
                _tablesOccupees.value = commandes.count { it.status == CommandeStatus.EN_COURS }
            }
        }
    }
}

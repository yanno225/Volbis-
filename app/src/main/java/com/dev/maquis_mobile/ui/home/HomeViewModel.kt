package com.dev.maquis_mobile.ui.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.dev.maquis_mobile.Boisson
import com.dev.maquis_mobile.CommandeDao
import com.dev.maquis_mobile.MaquisRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

data class DashboardStats(
    val revenuDuJour: Int = 0,
    val unitesVendues: Int = 0,
    val nombreCommandes: Int = 0,
    val revenuTotal: Int = 0,
    val stockTotal: Int = 0,
    val produitsEnRupture: Int = 0
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: MaquisRepository,
    private val commandeDao: CommandeDao
) : ViewModel() {

    // Exposer la liste des boissons en tant que LiveData
    val toutesLesBoissons: LiveData<List<Boisson>> = repository.toutesLesBoissons.asLiveData()

    // Statistiques du dashboard
    private val _dashboardStats = MutableStateFlow(DashboardStats())
    val dashboardStats: StateFlow<DashboardStats> = _dashboardStats.asStateFlow()

    init {
        calculerStatistiques()
    }

    private fun calculerStatistiques() {
        viewModelScope.launch {
            // Observer les commandes pour calculer les statistiques
            commandeDao.getAllCommandes().collectLatest { commandes ->
                val aujourdHui = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
                val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

                // Filtrer les commandes du jour
                val commandesDuJour = commandes.filter {
                    dateFormat.format(it.date) == aujourdHui
                }

                // Calculer le revenu du jour
                val revenuDuJour = commandesDuJour.sumOf { it.total }

                // Calculer le revenu total
                val revenuTotal = commandes.sumOf { it.total }

                // Nombre de commandes du jour
                val nombreCommandes = commandesDuJour.size

                // Observer les boissons pour calculer le stock et les unités vendues
                repository.toutesLesBoissons.collectLatest { boissons ->
                    val stockTotal = boissons.sumOf { it.quantite }
                    val produitsEnRupture = boissons.count { it.quantite < 5 }

                    // Calculer les unités vendues (estimation basée sur les commandes)
                    val unitesVendues = commandesDuJour.size * 2 // Estimation: 2 produits par commande en moyenne

                    _dashboardStats.value = DashboardStats(
                        revenuDuJour = revenuDuJour,
                        unitesVendues = unitesVendues,
                        nombreCommandes = nombreCommandes,
                        revenuTotal = revenuTotal,
                        stockTotal = stockTotal,
                        produitsEnRupture = produitsEnRupture
                    )
                }
            }
        }
    }

    fun rafraichirStatistiques() {
        calculerStatistiques()
    }
}

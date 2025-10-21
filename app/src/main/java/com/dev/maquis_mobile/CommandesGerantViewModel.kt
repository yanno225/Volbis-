package com.dev.maquis_mobile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject
import dagger.hilt.android.lifecycle.HiltViewModel

@HiltViewModel
class CommandesGerantViewModel @Inject constructor(
    private val commandeDao: CommandeDao
) : ViewModel() {
    val commandes: StateFlow<List<Commande>> = commandeDao.getAllCommandes()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
}

class CommandesGerantViewModelFactory(
    private val commandeDao: CommandeDao
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CommandesGerantViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CommandesGerantViewModel(commandeDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}


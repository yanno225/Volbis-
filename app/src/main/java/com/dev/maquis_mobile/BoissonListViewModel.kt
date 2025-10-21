package com.dev.maquis_mobile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BoissonListViewModel @Inject constructor(
    private val boissonRepository: BoissonRepository
) : ViewModel() {

    val boissons: StateFlow<List<Boisson>> = boissonRepository.allBoissons
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun deleteBoisson(boisson: Boisson) {
        viewModelScope.launch {
            boissonRepository.delete(boisson)
        }
    }

    fun updateBoisson(boisson: Boisson) {
        viewModelScope.launch {
            boissonRepository.update(boisson)
        }
    }

    fun addBoisson(boisson: Boisson) {
        viewModelScope.launch {
            boissonRepository.insert(boisson)
        }
    }
}


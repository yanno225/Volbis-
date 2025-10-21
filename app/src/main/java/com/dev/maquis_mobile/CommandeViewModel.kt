package com.dev.maquis_mobile

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class CommandeViewModel : ViewModel() {
    // Map pour stocker la quantité de chaque boisson par son id
    private val _quantites = MutableLiveData<Map<Int, Int>>(emptyMap())
    val quantites: LiveData<Map<Int, Int>> = _quantites

    fun augmenterQuantite(boisson: Boisson) {
        val current = _quantites.value ?: emptyMap()
        val updated = current.toMutableMap()
        updated[boisson.id] = (updated[boisson.id] ?: 0) + 1
        _quantites.value = updated
    }

    fun diminuerQuantite(boisson: Boisson) {
        val current = _quantites.value ?: emptyMap()
        val updated = current.toMutableMap()
        val currentQty = updated[boisson.id] ?: 0
        if (currentQty > 0) {
            updated[boisson.id] = currentQty - 1
            _quantites.value = updated
        }
    }
}


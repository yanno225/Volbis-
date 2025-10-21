package com.dev.maquis_mobile

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AddEditBoissonUiState(
    val nom: String = "",
    val format: String = "",
    val prix: String = "",
    val imagePath: String? = null,
    val isNewBoisson: Boolean = true,
    val isLoading: Boolean = false,
    val saveCompleted: Boolean = false
)

@HiltViewModel
class AddEditBoissonViewModel @Inject constructor(
    private val boissonRepository: BoissonRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val boissonId: Int? = savedStateHandle["boissonId"]

    private val _uiState = MutableStateFlow(AddEditBoissonUiState())
    val uiState = _uiState.asStateFlow()

    init {
        if (boissonId != null) {
            _uiState.update { it.copy(isLoading = true, isNewBoisson = false) }
            viewModelScope.launch {
                boissonRepository.getBoissonById(boissonId)?.let { boisson ->
                    _uiState.update {
                        it.copy(
                            nom = boisson.nom,
                            format = boisson.format,
                            prix = boisson.prix.toString(),
                            imagePath = boisson.imagePath,
                            isLoading = false
                        )
                    }
                }
            }
        }
    }

    fun onNomChange(newNom: String) {
        _uiState.update { it.copy(nom = newNom) }
    }

    fun onFormatChange(newFormat: String) {
        _uiState.update { it.copy(format = newFormat) }
    }

    fun onPrixChange(newPrix: String) {
        _uiState.update { it.copy(prix = newPrix) }
    }

    fun onImagePathChange(newPath: String?) {
        _uiState.update { it.copy(imagePath = newPath) }
    }

    fun saveBoisson() {
        viewModelScope.launch {
            val currentState = _uiState.value
            val boissonToSave = Boisson(
                id = boissonId ?: 0, // Si boissonId est null, c'est une nouvelle boisson (id=0)
                nom = currentState.nom,
                format = currentState.format,
                prix = currentState.prix.toIntOrNull() ?: 0,
                quantite = if(currentState.isNewBoisson) 0 else boissonRepository.getBoissonById(boissonId!!)?.quantite ?: 0, // On ne modifie pas la quantité ici
                imagePath = currentState.imagePath
            )

            if (currentState.isNewBoisson) {
                boissonRepository.insert(boissonToSave)
            } else {
                boissonRepository.update(boissonToSave)
            }
            _uiState.update { it.copy(saveCompleted = true) }
        }
    }

    suspend fun getBoissonById(id: Int): Boisson? {
        return boissonRepository.getBoissonById(id)
    }
}

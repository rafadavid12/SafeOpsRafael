package com.example.safeopsrafael.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.safeopsrafael.domain.model.Criticality
import com.example.safeopsrafael.domain.model.Incidence
import com.example.safeopsrafael.domain.repository.SafetyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class InspectionViewModel(
    private val repository: SafetyRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(InspectionUiState())
    val uiState: StateFlow<InspectionUiState> = _uiState.asStateFlow()

    val incidencesList: StateFlow<List<Incidence>> = repository.getIncidences()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val checklistItems = repository.getChecklistItems().toMutableList()

    init {
        loadChecklist()
    }

    fun loadChecklist() {
        evaluateSafetyRules()
    }

    fun toggleItemCompliance(itemId: Int, isCompliant: Boolean) {
        val index = checklistItems.indexOfFirst { it.id == itemId }
        if (index != -1) {
            val currentItem = checklistItems[index]
            checklistItems[index] = currentItem.copy(
                isCompliant = isCompliant,
                photoUri = if (isCompliant) null else currentItem.photoUri,
                notes = if (isCompliant) "" else currentItem.notes
            )
        }
        evaluateSafetyRules()
    }

    fun attachEvidence(itemId: Int, photoUri: String, notes: String) {
        val index = checklistItems.indexOfFirst { it.id == itemId }
        if (index != -1) {
            val currentItem = checklistItems[index]
            checklistItems[index] = currentItem.copy(
                photoUri = photoUri,
                notes = notes
            )
        }
        evaluateSafetyRules()
    }

    private fun evaluateSafetyRules() {
        val totalItems = checklistItems.size
        if (totalItems == 0) return

        val compliantCount = checklistItems.count { it.isCompliant }
        val score = (compliantCount.toFloat() / totalItems.toFloat()) * 100f
        val hasHighCriticalityFailure = checklistItems.any { !it.isCompliant && it.criticality == Criticality.ALTO }
        val requiresReinspection = score < 85f

        _uiState.update { currentState ->
            currentState.copy(
                checklist = checklistItems.toList(),
                scorePercentage = score,
                isCriticalStop = hasHighCriticalityFailure,
                criticalStopMessage = if (hasHighCriticalityFailure) {
                    "PARO CRÍTICO / DETENCIÓN DE LABORES: Se detectó un hallazgo en una norma de criticidad ALTA."
                } else null,
                requiresReinspection24h = requiresReinspection
            )
        }
    }

    fun createIncidenceFromFailure(itemId: Int, latitude: Double, longitude: Double) {
        val item = checklistItems.find { it.id == itemId } ?: return
        val timeStamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())

        val newIncidence = Incidence(
            itemTitle = item.title,
            normativeCode = item.normativeCode,
            criticality = item.criticality,
            description = item.notes.ifBlank { item.description },
            photoUri = item.photoUri,
            latitude = latitude,
            longitude = longitude,
            timestamp = timeStamp,
            status = "Abierto"
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                repository.insertIncidence(newIncidence)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        userMessage = "Incidencia sincronizada con éxito en Firebase y Room."
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        userMessage = "Guardado localmente. Error al sincronizar con Firebase: ${e.localizedMessage}"
                    )
                }
            }
        }
    }

    fun updateIncidenceStatus(incidence: Incidence, newStatus: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                repository.updateIncidence(incidence.copy(status = newStatus))
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        userMessage = "Estatus actualizado correctamente."
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        userMessage = "Error al actualizar en Firebase: ${e.localizedMessage}"
                    )
                }
            }
        }
    }

    fun clearUserMessage() {
        _uiState.update { it.copy(userMessage = null) }
    }
}
package com.example.safeopsrafael.ui.viewmodel

import com.example.safeopsrafael.domain.model.ChecklistItem

data class InspectionUiState(
    val checklist: List<ChecklistItem> = emptyList(),
    val scorePercentage: Float = 100f,
    val isCriticalStop: Boolean = false,
    val criticalStopMessage: String? = null,
    val requiresReinspection24h: Boolean = false,
    val isLoading: Boolean = false,
    val userMessage: String? = null
)
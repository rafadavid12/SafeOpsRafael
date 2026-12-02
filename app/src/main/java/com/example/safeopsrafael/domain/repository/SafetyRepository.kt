package com.example.safeopsrafael.domain.repository

import com.example.safeopsrafael.domain.model.ChecklistItem
import com.example.safeopsrafael.domain.model.Incidence
import com.example.safeopsrafael.domain.model.Normative
import com.example.safeopsrafael.domain.model.User
import kotlinx.coroutines.flow.Flow

interface SafetyRepository {
    fun getCurrentUser(): User
    fun getNormatives(): List<Normative>
    fun getChecklistItems(): List<ChecklistItem>
    fun getIncidences(): Flow<List<Incidence>>
    suspend fun insertIncidence(incidence: Incidence)
    suspend fun updateIncidence(incidence: Incidence)
}
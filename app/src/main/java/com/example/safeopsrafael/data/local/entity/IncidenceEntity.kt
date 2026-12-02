package com.example.safeopsrafael.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "incidences")
data class IncidenceEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val itemTitle: String,
    val normativeCode: String,
    val criticality: String,
    val description: String,
    val photoUri: String?,
    val latitude: Double,
    val longitude: Double,
    val timestamp: String,
    val status: String
)
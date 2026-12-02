package com.example.safeopsrafael.data.remote.model

data class IncidenceRemoteDto(
    val id: String = "",
    val itemTitle: String = "",
    val normativeCode: String = "",
    val criticality: String = "BAJO",
    val description: String = "",
    val photoUrl: String = "", // Aquí se guardará el string en Base64
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val timestamp: String = "",
    val status: String = "Abierto"
)
package com.example.safeopsrafael.domain.model

enum class Criticality {
    ALTO, MEDIO, BAJO
}

enum class InspectionModule(val displayName: String) {
    EPP("Equipo de Protección Personal"),
    MAQUINARIA("Maquinaria y Herramientas"),
    ENTORNO("Condiciones del Entorno")
}

data class User(
    val name: String,
    val email: String,
    val role: String = "Inspector de Seguridad Operacional"
)

data class Normative(
    val code: String,
    val description: String
)

data class ChecklistItem(
    val id: Int,
    val module: InspectionModule,
    val title: String,
    val description: String,
    val normativeCode: String,
    val criticality: Criticality,
    var isCompliant: Boolean = true,
    var photoUri: String? = null,
    var notes: String = ""
)

// Modelo de Dominio puro
data class Incidence(
    val id: Int = 0,
    val itemTitle: String,
    val normativeCode: String,
    val criticality: Criticality,
    val description: String,
    val photoUri: String?,
    val latitude: Double,
    val longitude: Double,
    val timestamp: String,
    val status: String = "Abierto"
)
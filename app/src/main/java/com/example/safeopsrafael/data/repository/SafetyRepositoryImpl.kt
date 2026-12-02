package com.example.safeopsrafael.data.repository

import android.content.Context
import androidx.compose.runtime.mutableStateListOf
import com.example.safeopsrafael.data.local.dao.IncidenceDao
import com.example.safeopsrafael.data.mapper.IncidenceMapper
import com.example.safeopsrafael.data.remote.model.FirebaseSafetyDataSource
import com.example.safeopsrafael.domain.model.ChecklistItem
import com.example.safeopsrafael.domain.model.Criticality
import com.example.safeopsrafael.domain.model.Incidence
import com.example.safeopsrafael.domain.model.InspectionModule
import com.example.safeopsrafael.domain.model.Normative
import com.example.safeopsrafael.domain.model.User
import com.example.safeopsrafael.domain.repository.SafetyRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SafetyRepositoryImpl(
    private val context: Context,
    private val incidenceDao: IncidenceDao,
    private val remoteSource: FirebaseSafetyDataSource = FirebaseSafetyDataSource()
) : SafetyRepository {

    override fun getCurrentUser(): User = User(
        name = "Rafael David Mota López",
        email = "L22280355@toluca.tecnm.mx"
    )

    override fun getNormatives(): List<Normative> = listOf(
        Normative("NOM-017-STPS-2008", "Equipo de protección personal en centros de trabajo."),
        Normative("NOM-009-STPS-2011", "Condiciones de seguridad para realizar trabajos en altura."),
        Normative("NOM-002-STPS-2010", "Prevención y protección contra incendios."),
        Normative("NOM-004-STPS-1999", "Sistemas de protección y candados LOTO en maquinaria."),
        Normative("NOM-001-STPS-2008", "Edificios e instalaciones en los centros de trabajo.")
    )

    private val initialChecklist = mutableStateListOf(
        ChecklistItem(1, InspectionModule.EPP, "Casco de seguridad", "Ausencia de fisuras, caducidad del tafilete y barbiquejo ajustado.", "NOM-017-STPS-2008", Criticality.ALTO),
        ChecklistItem(2, InspectionModule.EPP, "Calzado de protección", "Suela antideslizante en buen estado y casquillo intacto.", "NOM-017-STPS-2008", Criticality.MEDIO),
        ChecklistItem(3, InspectionModule.EPP, "Arnés y líneas de vida", "Estado de las costuras, ausencia de desgaste por fricción o químicos.", "NOM-009-STPS-2011", Criticality.ALTO),
        ChecklistItem(4, InspectionModule.EPP, "Protección ocular y auditiva", "Disponibilidad y uso efectivo según la zona de trabajo.", "NOM-017-STPS-2008", Criticality.BAJO),
        ChecklistItem(5, InspectionModule.MAQUINARIA, "Extintores de incendios", "Presión en manómetro (zona verde), sello de seguridad intacto.", "NOM-002-STPS-2010", Criticality.MEDIO),
        ChecklistItem(6, InspectionModule.MAQUINARIA, "Sistemas eléctricos y tableros", "Candado de bloqueo/etiquetado (LOTO), cables sin partes expuestas.", "NOM-004-STPS-1999", Criticality.ALTO),
        ChecklistItem(7, InspectionModule.MAQUINARIA, "Andamios y plataformas", "Presencia de tarjeta de autorización verde ('Apto para uso').", "NOM-009-STPS-2011", Criticality.ALTO),
        ChecklistItem(8, InspectionModule.ENTORNO, "Vías de evacuación y salidas", "Despejadas, señalizadas y con iluminación de respaldo.", "NOM-002-STPS-2010", Criticality.ALTO),
        ChecklistItem(9, InspectionModule.ENTORNO, "Orden y limpieza", "Ausencia de derrames de aceites/sustancias químicas.", "NOM-001-STPS-2008", Criticality.MEDIO)
    )

    override fun getChecklistItems(): List<ChecklistItem> = initialChecklist

    override fun getIncidences(): Flow<List<Incidence>> {
        return incidenceDao.getAllIncidences().map { list ->
            list.map { IncidenceMapper.toDomain(it) }
        }
    }

    override suspend fun insertIncidence(incidence: Incidence) {
        // 1. Guardar primero en Room
        incidenceDao.insertIncidence(IncidenceMapper.toEntity(incidence))

        // 2. Convertir imagen a Base64 si existe una ruta/URI
        var photoBase64 = ""
        if (!incidence.photoUri.isNullOrBlank()) {
            photoBase64 = remoteSource.uriToBase64(context, incidence.photoUri)
        }

        // 3. Mapear y enviar a Firestore
        val remoteDto = IncidenceMapper.toRemoteDto(incidence, photoBase64)
        remoteSource.saveOrUpdateIncidence(remoteDto)
    }

    override suspend fun updateIncidence(incidence: Incidence) {
        incidenceDao.updateIncidence(IncidenceMapper.toEntity(incidence))
        val remoteDto = IncidenceMapper.toRemoteDto(incidence)
        remoteSource.saveOrUpdateIncidence(remoteDto)
    }
}
package com.example.safeopsrafael.data.mapper

import com.example.safeopsrafael.data.local.entity.IncidenceEntity
import com.example.safeopsrafael.data.remote.model.IncidenceRemoteDto
import com.example.safeopsrafael.domain.model.Criticality
import com.example.safeopsrafael.domain.model.Incidence

object IncidenceMapper {

    // ==========================================
    // 1. ROOM ENTITY <---> DOMAIN MODEL
    // ==========================================
    fun toDomain(entity: IncidenceEntity): Incidence {
        return Incidence(
            id = entity.id,
            itemTitle = entity.itemTitle,
            normativeCode = entity.normativeCode,
            criticality = try {
                Criticality.valueOf(entity.criticality.uppercase())
            } catch (_: Exception) {
                Criticality.BAJO
            },
            description = entity.description,
            photoUri = entity.photoUri,
            latitude = entity.latitude,
            longitude = entity.longitude,
            timestamp = entity.timestamp,
            status = entity.status
        )
    }

    fun toEntity(domain: Incidence): IncidenceEntity {
        return IncidenceEntity(
            id = domain.id,
            itemTitle = domain.itemTitle,
            normativeCode = domain.normativeCode,
            criticality = domain.criticality.name,
            description = domain.description,
            photoUri = domain.photoUri,
            latitude = domain.latitude,
            longitude = domain.longitude,
            timestamp = domain.timestamp,
            status = domain.status
        )
    }

    // ==========================================
    // 2. DOMAIN MODEL <---> FIREBASE DTO
    // ==========================================
    fun toRemoteDto(domain: Incidence, remotePhotoUrl: String? = null): IncidenceRemoteDto {
        return IncidenceRemoteDto(
            id = if (domain.id != 0) domain.id.toString() else "",
            itemTitle = domain.itemTitle,
            normativeCode = domain.normativeCode,
            criticality = domain.criticality.name,
            description = domain.description,
            photoUrl = remotePhotoUrl ?: domain.photoUri ?: "",
            latitude = domain.latitude,
            longitude = domain.longitude,
            timestamp = domain.timestamp,
            status = domain.status
        )
    }

    fun toDomain(dto: IncidenceRemoteDto): Incidence {
        return Incidence(
            id = dto.id.toIntOrNull() ?: 0,
            itemTitle = dto.itemTitle,
            normativeCode = dto.normativeCode,
            criticality = try {
                Criticality.valueOf(dto.criticality.uppercase())
            } catch (_: Exception) {
                Criticality.BAJO
            },
            description = dto.description,
            photoUri = dto.photoUrl.ifBlank { null },
            latitude = dto.latitude,
            longitude = dto.longitude,
            timestamp = dto.timestamp,
            status = dto.status
        )
    }
}
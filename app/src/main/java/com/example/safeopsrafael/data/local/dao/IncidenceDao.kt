package com.example.safeopsrafael.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.safeopsrafael.data.local.entity.IncidenceEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface IncidenceDao {

    @Query("SELECT * FROM incidences ORDER BY id DESC")
    fun getAllIncidences(): Flow<List<IncidenceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIncidence(incidence: IncidenceEntity)

    @Update
    suspend fun updateIncidence(incidence: IncidenceEntity)
}
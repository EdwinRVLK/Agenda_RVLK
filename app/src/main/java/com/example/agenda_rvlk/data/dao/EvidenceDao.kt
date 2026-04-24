package com.example.agenda_rvlk.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.agenda_rvlk.data.entity.EvidenceEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface EvidenceDao {
    // Obtener las fotos de un servicio específico (para armar tu PDF)
    @Query("SELECT * FROM evidences WHERE serviceId = :serviceId")
    fun getEvidencesForService(serviceId: Int): Flow<List<EvidenceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvidence(evidence: EvidenceEntity): Long
}